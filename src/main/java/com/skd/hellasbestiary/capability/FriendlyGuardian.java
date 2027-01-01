package com.skd.hellasbestiary.capability;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public class FriendlyGuardian implements IFriendlyGuardian {

    public static final IFriendlyGuardian EMPTY = new FriendlyGuardian();

    private boolean enabled = true;

    public FriendlyGuardian() {
    }

    private FriendlyGuardian(final boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public void setEnabled(final boolean enabledIn) {
        this.enabled = enabledIn;
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {

        private final IFriendlyGuardian instance;
        private final LazyOptional<IFriendlyGuardian> storage;

        public Provider() {
            instance = new FriendlyGuardian(false);
            storage = LazyOptional.of(() -> instance);
        }

        @Override
        public <T> LazyOptional<T> getCapability(final Capability<T> cap, final Direction side) {
            if (cap == HellasBestiary.FRIENDLY_GUARDIAN_CAP) {
                return storage.cast();
            }
            return LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT(final HolderLookup.Provider provider) {
            return instance.serializeNBT();
        }

        @Override
        public void deserializeNBT(final HolderLookup.Provider provider, final CompoundTag nbt) {
            instance.deserializeNBT(nbt);
        }
    }
}
