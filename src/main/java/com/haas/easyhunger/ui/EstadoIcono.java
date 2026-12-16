package com.haas.easyhunger.ui;

/**
 * Lo que muestra el icono de cada barra (1.5.38): normal, con el buff puesto o con el debuff.
 *
 * Antes lo pintaba el cliente en su zona de efectos ({@code StatusEffectIcon}), que no se oculta
 * junto con nuestras barras. Ahora es parte de ellas.
 */
public enum EstadoIcono {
    NORMAL("Icon"),
    BUFF("Effect"),
    DEBUFF("Debuff");

    private final String sufijo;

    EstadoIcono(String sufijo) {
        this.sufijo = sufijo;
    }

    /** Si por config coinciden los dos, gana el debuff: es el que pide hacer algo. */
    public static EstadoIcono de(boolean buff, boolean debuff) {
        if (debuff) return DEBUFF;
        return buff ? BUFF : NORMAL;
    }

    /** @param recurso {@code "Hunger"} o {@code "Water"} */
    public String textura(String recurso) {
        return "HUD/Hunger/" + recurso + sufijo + ".png";
    }
}
