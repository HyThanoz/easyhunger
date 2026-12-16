package com.haas.easyhunger.components;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.haas.easyhunger.EasyHunger;

import javax.annotation.Nullable;

public class HungerComponent implements Component<EntityStore> {
    public static final BuilderCodec<HungerComponent> CODEC = BuilderCodec.builder(HungerComponent.class, HungerComponent::new)
            .append(new KeyedCodec<>("HungerLevel", Codec.FLOAT),
                    HungerComponent::setHungerLevel,
                    HungerComponent::getHungerLevel).add()
            // 1.5.36: saved as "Version" in the player data, to be able to convert it later.
            .versioned().codecVersion(1)
            .build();

    private float elapsedTime = 0.0f;
    private float lowestStaminaSeen = 10.0f;
    private float hungerLevel;
    // Optimization: Track last sent level to avoid spamming HUD updates
    private float lastSentHunger = -1.0f;
    
    // Pausa por inactividad (estado compartido con la sed por la clase IdleTracker)
    private final IdleTracker idle = new IdleTracker();

    // Low-level warning stage already shown (0 none, 1 low, 2 critical). Runtime only, not saved.
    private int avisoEtapa = 0;

    // Last jump that cost hunger and last food or drink block placed, in System.currentTimeMillis().
    // 0 = never. Runtime only, not saved (1.5.37).
    private long lastJump = 0L;
    private long lastBlockPlace = 0L;

    public HungerComponent() {
        this.hungerLevel = EasyHunger.get().getConfig().getMaxHunger(); // Max hunger level from config
    }

    public HungerComponent (float hungerLevel) {
        this.hungerLevel = hungerLevel;
    }

    public HungerComponent (HungerComponent other) {
        this.hungerLevel = other.hungerLevel;
        this.elapsedTime = other.elapsedTime;
        this.lowestStaminaSeen = other.lowestStaminaSeen;
        this.idle.copyIdleTimeFrom(other.idle);
        this.lastJump = other.lastJump;
        this.lastBlockPlace = other.lastBlockPlace;
    }

    @Nullable
    @Override
    public Component<EntityStore> clone() {
        return new HungerComponent(this);
    }

    public float getElapsedTime () {
        return this.elapsedTime;
    }
    public void addElapsedTime (float deltaTime) {
        this.elapsedTime += deltaTime;
    }
    public void resetElapsedTime () {
        this.elapsedTime = 0.0f;
    }

    public float getAndResetLowestStaminaSeen() {
        float lowestStaminaSeen = this.lowestStaminaSeen;
        this.lowestStaminaSeen = 10.0f;
        return lowestStaminaSeen;
    }
    public void setStaminaSeen(float stamina) {
        if (stamina > this.lowestStaminaSeen) return;
        this.lowestStaminaSeen = stamina;
    }

    public float getLastSentHunger() { return lastSentHunger; }
    public void setLastSentHunger(float v) { this.lastSentHunger = v; }

    public int getAvisoEtapa() { return avisoEtapa; }
    public void setAvisoEtapa(int v) { this.avisoEtapa = v; }

    public long getLastJump() { return lastJump; }
    public void setLastJump(long v) { this.lastJump = v; }

    public long getLastBlockPlace() { return lastBlockPlace; }
    public void setLastBlockPlace(long v) { this.lastBlockPlace = v; }

    // WellFed system elapsed time tracking
    private float wellFedElapsedTime = 0.0f;
    public float getWellFedElapsedTime() { return wellFedElapsedTime; }
    public void addWellFedElapsedTime(float dt) { wellFedElapsedTime += dt; }
    public void resetWellFedElapsedTime() { wellFedElapsedTime = 0.0f; }

    public IdleTracker getIdleTracker() { return idle; }

    public float getHungerLevel () {
        return this.hungerLevel;
    }
    public void setHungerLevel (float hungerLevel) {
        if (!Float.isFinite(hungerLevel)) return; // NaN would stick forever (every comparison is false)
        float max = EasyHunger.get().getConfig().getMaxHunger();
        this.hungerLevel = Math.max(0.0f, Math.min(hungerLevel, max));
    }
    public void feed (float amount) {
        if (!Float.isFinite(amount) || amount <= 0.0f) return;
        float max = EasyHunger.get().getConfig().getMaxHunger();
        this.hungerLevel = Math.min(this.hungerLevel + amount, max);
    }
    public void starve(float amount) {
        // 1.5.30: a negative amount (e.g. a negative biome multiplier) raised hunger past the max.
        if (!Float.isFinite(amount) || amount <= 0.0f) return;
        this.hungerLevel = Math.max(this.hungerLevel - amount, 0.0f);
    }

    public static ComponentType<EntityStore, HungerComponent> getComponentType() {
        return EasyHunger.get().getHungerComponentType();
    }
}



