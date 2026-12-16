package com.haas.easyhunger.systems;

import com.haas.easyhunger.EasyHunger;
import com.haas.easyhunger.EasyHungerUtils;
import com.haas.easyhunger.components.HungerComponent;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.protocol.MovementStates;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.movement.MovementStatesComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.haas.easyhunger.utils.HungerProtectionUtils;
import com.haas.easyhunger.utils.WorldGate;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;


/**
 * System that decreases hunger when a player jumps.
 * Uses a cooldown to prevent draining hunger every tick while int the air.
 */
public class EasyHungerJumpSystem extends EntityTickingSystem<EntityStore> {

    /** Minimum time between two jumps that cost hunger (or thirst). */
    static final long JUMP_COOLDOWN_MS = 500;

    public EasyHungerJumpSystem() {
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(Player.getComponentType(), MovementStatesComponent.getComponentType());
    }

    @Override
    public void tick(
            float dt,
            int index,
            @NonNullDecl ArchetypeChunk<EntityStore> chunk,
            @NonNullDecl Store<EntityStore> store,
            @NonNullDecl CommandBuffer<EntityStore> commandBuffer
    ) {
        // Mundo excluido: saltar en el lobby no cuesta hambre.
        if (!WorldGate.isActive(store)) return;

        MovementStatesComponent movementComp = chunk.getComponent(index, MovementStatesComponent.getComponentType());
        if (movementComp == null) return;

        MovementStates states = movementComp.getMovementStates();
        if (states == null) return;

        // Check if jumping (but not swimming or flying)
        if (states.jumping && !states.swimming && !states.flying) {
            // 1.5.36: the cheap checks go first. "jumping" is true on every tick of the jump, so the
            // safe zone was looked up each time even inside the cooldown.
            float jumpCost = EasyHunger.get().getConfig().getJumpHungerCost();
            if (jumpCost <= 0) return;

            HungerComponent hunger = chunk.getComponent(index, HungerComponent.getComponentType());
            if (hunger == null) return;

            long currentTime = System.currentTimeMillis();
            if (currentTime - hunger.getLastJump() < JUMP_COOLDOWN_MS) return;

            PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
            if (playerRef == null) return;

            // Skip hunger drain in Creative mode
            Player player = chunk.getComponent(index, Player.getComponentType());
            if (player != null && player.getGameMode() == com.hypixel.hytale.protocol.GameMode.Creative) return;
            
            // Skip hunger drain in safe zones
            if (HungerProtectionUtils.isSafe(playerRef)) return;

            // Sets the level and updates the HUD
            EasyHungerUtils.setPlayerHungerLevel(chunk.getReferenceTo(index), commandBuffer,
                    Math.max(0, hunger.getHungerLevel() - jumpCost));
            hunger.setLastJump(currentTime);
        }
    }
}
