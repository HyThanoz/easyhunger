package com.haas.easyhunger.utils;

import com.haas.easyhunger.EasyHungerUtils;
import com.haas.easyhunger.systems.WellFedSystem;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.OverlapBehavior;
import com.hypixel.hytale.server.core.entity.effect.ActiveEntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/**
 * Quita el icono viejo de los efectos que el jugador trae guardados de antes de la 1.5.38.
 *
 * Hytale guarda el icono DENTRO de cada efecto activo del jugador, no lo vuelve a leer del asset.
 * Nourished y Hydrated son infinitos, asi que sin esto quien ya los tuviera seguiria viendo el
 * icono en la zona de efectos para siempre. Se pone otra vez el mismo efecto, con el tiempo que le
 * quedaba, y ya sale sin icono. Cada jugador pasa por aqui una sola vez de verdad: despues no queda
 * ningun icono guardado que encontrar.
 */
public final class IconosGuardados {

    private static final String[] EFECTOS = {
        WellFedSystem.NOURISHED_EFFECT_ID,
        WellFedSystem.HYDRATED_EFFECT_ID,
        EasyHungerUtils.hungryEntityEffectId,
        EasyHungerUtils.starvingEntityEffectId,
        EasyHungerUtils.dehydratedEntityEffectId
    };

    private IconosGuardados() {
    }

    /** En el hilo del mundo del jugador. Devuelve cuantos efectos renovo. */
    public static int limpiar(Ref<EntityStore> ref, ComponentAccessor<EntityStore> accessor) {
        EffectControllerComponent controller = accessor.getComponent(ref, EffectControllerComponent.getComponentType());
        if (controller == null) return 0;
        int renovados = 0;
        for (String id : EFECTOS) {
            int indice = EntityEffect.getAssetMap().getIndex(id);
            ActiveEntityEffect activo = controller.getActiveEffects().get(indice);
            if (activo == null || !tieneIcono(activo)) continue;
            EntityEffect efecto = EntityEffect.getAssetMap().getAsset(id);
            // Si alguien repone el icono con su propio asset, se respeta (y no se renueva en cada entrada).
            if (efecto == null || efecto.getStatusEffectIcon() != null) continue;

            boolean infinito = activo.isInfinite();
            float restante = activo.getRemainingDuration();
            controller.removeEffect(ref, indice, accessor);
            if (infinito) {
                controller.addEffect(ref, efecto, accessor);
            } else if (restante > 0.0f) {
                controller.addEffect(ref, efecto, restante, OverlapBehavior.OVERWRITE, accessor);
            }
            renovados++;
        }
        return renovados;
    }

    /** El icono no tiene getter; se mira en lo mismo que el servidor guarda del efecto. */
    static boolean tieneIcono(ActiveEntityEffect activo) {
        return ActiveEntityEffect.CODEC.encode(activo, new ExtraInfo()).containsKey("StatusEffectIcon");
    }
}
