package com.skd.hellasbestiary.capability;

public class FriendlyGuardian implements IFriendlyGuardian {

    public static final IFriendlyGuardian EMPTY = new FriendlyGuardian();

    private boolean enabled = true;

    public FriendlyGuardian() {
    }

    public FriendlyGuardian(final boolean enabled) {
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
}
