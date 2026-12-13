package com.knightlypixels.sculkresonance.soulbar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class PlayerSoulData implements INBTSerializable<CompoundTag> {
    private int soul = 0;
    private int lastSoul = 0;
    private int inactivityTicks = 0;
    private static final int MAX_INACTIVITY_TICKS = 100;

    public int getSoul() {
        return soul;
    }

    public void setSoul(int newSoul) {
        if (newSoul != soul) {
            lastSoul = soul;
            soul = newSoul;
            inactivityTicks = 0;
        }
    }

    public void addSoul(int amount) {
        setSoul(Math.min(100, Math.max(0, soul + amount)));
    }

    public void clientTick() {
        if (soul == lastSoul) {
            if (inactivityTicks < MAX_INACTIVITY_TICKS) {
                inactivityTicks++;
            }
        } else {
            lastSoul = soul;
            inactivityTicks = 0;
        }
    }

    public boolean shouldRender() {
        return inactivityTicks < MAX_INACTIVITY_TICKS;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("soul", this.soul);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.soul = nbt.getInt("soul");
        this.lastSoul = this.soul;
    }
}