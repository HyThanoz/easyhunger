package com.haas.easyhunger.systems;

import com.haas.easyhunger.EasyHunger;
import com.haas.easyhunger.components.HungerComponent;
import com.haas.easyhunger.components.ThirstComponent;
import com.haas.easyhunger.utils.WorldGate;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class EasyHungerBlockPlaceSystem extends EntityEventSystem<EntityStore, PlaceBlockEvent> {

    /** The inventory drops in the same tick as the placement or the next one. */
    private static final long BLOCK_PLACE_GUARD_MS = 100;

    /** True if the inventory change comes from placing a food or drink block, not from consuming it. */
    static boolean justPlaced(long lastBlockPlace) {
        return System.currentTimeMillis() - lastBlockPlace < BLOCK_PLACE_GUARD_MS;
    }

    public EasyHungerBlockPlaceSystem() {
        super(PlaceBlockEvent.class);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(Player.getComponentType(), PlayerRef.getComponentType());
    }

    @Override
    public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> chunk,
                       @Nonnull Store<EntityStore> store,
                       @Nonnull CommandBuffer<EntityStore> commandBuffer,
                       @Nonnull PlaceBlockEvent event) {
        
        if (event.isCancelled()) return;

        // Mundo excluido: no se registra el timestamp de colocacion. Si se registrara, colocar un
        // bloque de agua en el lobby afectaria a la deteccion de bebida al volver al mundo normal.
        if (!WorldGate.isActive(store)) return;

        ItemStack item = event.getItemInHand();
        if (item == null) return;
        
        // Get player component
        PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
        if (playerRef == null) return;

        String itemId = item.getItemId();
        
        // Remove leading asterisk if present (Hytale adds this for state variants)
        if (itemId != null && itemId.startsWith("*")) {
            itemId = itemId.substring(1);
        }
        
        // Clean up itemId just like in handlers
        if (itemId != null && itemId.contains(":")) {
             itemId = itemId.substring(0, itemId.indexOf(":"));
        }

        // Only register timestamp if this item is configured as a drink OR food in EasyHunger
        Float drinkValue = EasyHunger.get().getDrinksConfig().getDrinkValue(itemId);
        Float foodValue = EasyHunger.get().getFoodsConfig().getFoodValue(itemId);
        
        if ((drinkValue != null && drinkValue > 0) || (foodValue != null && foodValue > 0)) {
            long now = System.currentTimeMillis();
            HungerComponent hunger = chunk.getComponent(index, HungerComponent.getComponentType());
            if (hunger != null) hunger.setLastBlockPlace(now);
            // Missing if thirst is disabled
            ThirstComponent thirst = chunk.getComponent(index, ThirstComponent.getComponentType());
            if (thirst != null) thirst.setLastBlockPlace(now);
        }
    }
}
