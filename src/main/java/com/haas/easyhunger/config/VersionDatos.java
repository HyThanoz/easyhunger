package com.haas.easyhunger.config;

import com.hypixel.hytale.codec.ExtraInfo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Data versions (1.5.36). Every config file and player component is saved with the native "Version"
 * key ({@code versioned()} in BuilderCodec). Data without it was written by 1.5.35 or older: version 0.
 *
 * To change a saved format later: raise the VERSION of that class and convert the old data when it is
 * loaded. A file from a newer version of the mod can not be read by an older one.
 */
final class VersionDatos {

    private VersionDatos() {
    }

    /**
     * Version of the data being decoded, or 0 if there is no file: Codec.getDefaultValue() also runs
     * afterDecode, with an ExtraInfo whose version is not a real one.
     */
    static int leida(ExtraInfo info, int actual) {
        int version = info.getVersion();
        return version >= 0 && version <= actual ? version : 0;
    }

    /**
     * The values of a file plus the defaults it does not know yet. A default that the admin deleted
     * is not new, so it stays deleted.
     *
     * @param leida  version of the file. Version 0 files get every default one last time, as before
     * @param nuevas for each version, the keys whose default was added in it
     */
    static Map<String, Float> unir(Map<String, Float> actuales, Map<String, Float> porDefecto,
                                   int leida, Map<Integer, Set<String>> nuevas) {
        Map<String, Float> out = new LinkedHashMap<>(actuales);
        if (leida < 1) {
            porDefecto.forEach(out::putIfAbsent);
            return out;
        }
        for (Map.Entry<Integer, Set<String>> version : nuevas.entrySet()) {
            if (version.getKey() <= leida) continue;
            for (String clave : version.getValue()) {
                Float valor = porDefecto.get(clave);
                if (valor != null) out.putIfAbsent(clave, valor);
            }
        }
        return out;
    }
}
