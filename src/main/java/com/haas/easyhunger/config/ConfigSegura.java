package com.haas.easyhunger.config;

import com.haas.easyhunger.EasyHunger;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.util.RawJsonReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;

/**
 * Checks a config file before the server loads it (1.5.35).
 *
 * A file that can not be decoded (a missing comma, text where a number goes) makes
 * {@code Config.load()} fail, and the server waits for every plugin's configs before setup(): one
 * broken file stopped the whole server from starting. Now the broken file is renamed, so nothing the
 * admin wrote is lost, and the mod starts with the default values.
 */
public final class ConfigSegura {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ConfigSegura() {
    }

    /**
     * Never throws.
     *
     * @return the new path of the broken file, or null if the file is fine, does not exist or could
     *         not be moved.
     */
    public static Path apartarSiEstaRoto(Path carpeta, String nombre, Codec<?> codec) {
        Path archivo = carpeta.resolve(nombre + ".json");
        if (!Files.exists(archivo)) return null;

        try {
            // A disk or permission problem is not a broken file: leave it where it is.
            Files.readAllBytes(archivo);
        } catch (IOException | RuntimeException e) {
            EasyHunger.LOGGER.at(Level.SEVERE).withCause(e).log("Cannot read " + archivo);
            return null;
        }

        try {
            comprobar(archivo, codec);
            return null;
        } catch (Exception e) {
            return apartar(archivo, e);
        }
    }

    /** Same decoding as Config.load(), with its own ExtraInfo so a failure leaves nothing behind. */
    private static void comprobar(Path archivo, Codec<?> codec) throws IOException {
        ExtraInfo info = new ExtraInfo();
        EasyHungerConfig.avisarAlCorregir = false; // the real load logs those warnings
        try (RawJsonReader lector = RawJsonReader.fromPath(archivo, new char[RawJsonReader.DEFAULT_CHAR_BUFFER_SIZE])) {
            if (codec.decodeJson(lector, info) == null) throw new IOException("empty config");
            info.getValidationResults().logOrThrowValidatorExceptions(EasyHunger.LOGGER);
        } finally {
            EasyHungerConfig.avisarAlCorregir = true;
        }
    }

    private static Path apartar(Path archivo, Exception motivo) {
        Path destino = archivo.resolveSibling(
                archivo.getFileName() + ".roto-" + LocalDateTime.now().format(FECHA));
        try {
            Files.move(archivo, destino);
        } catch (IOException | RuntimeException e) {
            e.addSuppressed(motivo);
            EasyHunger.LOGGER.at(Level.SEVERE).withCause(e)
                    .log(archivo + " is broken and could not be renamed. Fix it by hand");
            return null;
        }
        EasyHunger.LOGGER.at(Level.SEVERE).withCause(motivo)
                .log(archivo.getFileName() + " is broken, EasyHunger starts with the default values. Your file is now "
                        + destino.getFileName() + ". To recover it, stop the server, fix it and give it back its name");
        return destino;
    }
}
