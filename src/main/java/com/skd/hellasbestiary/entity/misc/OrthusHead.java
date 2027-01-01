package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.util.SummonBossUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

public class OrthusHead extends ItemEntity {

    public OrthusHead(final EntityType<? extends ItemEntity> entityType, final Level world) {
        super(entityType, world);
    }

    public OrthusHead(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
        this(level, x, y, z, itemStack, level.getRandom().nextDouble() * 0.2D - 0.1D, 0.2D, level.getRandom().nextDouble() * 0.2D - 0.1D);
    }

    public OrthusHead(final Level level, final double x, final double y, final double z, final ItemStack itemStack,
                      final double dx, final double dy, final double dz) {
        super(EntityTypes.ITEM, level);
        this.setPos(x, y, z);
        this.setDeltaMovement(dx, dy, dz);
        this.setItem(itemStack);
        this.lifespan = itemStack.isEmpty() ? 6000 : itemStack.getEntityLifespan(level);
    }

    public static OrthusHead create(final Level level, final double posX, final double posY, final double posZ, final ItemStack itemstack) {
        return new OrthusHead(level, posX, posY, posZ, itemstack);
    }

    @Override
    public void remove(final Entity.RemovalReason reason) {
        if (!this.level().isClientSide() && this.isOnFire()) {
            SummonBossUtil.onOrthusHeadBurned(this.level(), this.blockPosition(), getThrowerUuid());
        }
        super.remove(reason);
    }

    @Nullable
    private UUID getThrowerUuid() {
        final Entity thrower = this.getOwner();
        return thrower != null ? thrower.getUUID() : null;
    }
}
