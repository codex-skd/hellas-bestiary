package com.skd.hellasbestiary.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

public class WaterAnimalMoveControl extends MoveControl {

    protected final PathfinderMob waterAnimal;

    public WaterAnimalMoveControl(final PathfinderMob entity) {
        super(entity);
        this.waterAnimal = entity;
    }

    @Override
    public void tick() {
        if (this.waterAnimal.isInWaterOrBubble()) {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
                final double dx = this.wantedX - this.waterAnimal.getX();
                final double dy = this.wantedY - this.waterAnimal.getY();
                final double dz = this.wantedZ - this.waterAnimal.getZ();
                final double distance = dx * dx + dy * dy + dz * dz;
                if (distance < 2.500000277905201E-7D) {
                    this.mob.setSpeed(0.0F);
                    return;
                }
                final float yaw = (float) (Math.atan2(dz, dx) * (180.0F / Math.PI)) - 90.0F;
                this.waterAnimal.setYRot(this.rotlerp(this.waterAnimal.getYRot(), yaw, 10.0F));
                this.waterAnimal.yBodyRot = this.waterAnimal.getYRot();
                this.waterAnimal.yHeadRot = this.waterAnimal.getYRot();
                final float speed = (float) (this.speedModifier * this.waterAnimal.getAttributeValue(Attributes.MOVEMENT_SPEED));
                this.waterAnimal.setSpeed(speed);
                this.waterAnimal.setDeltaMovement(this.waterAnimal.getDeltaMovement().add(
                        (double) speed * dx * 0.005D, (double) speed * dy * 0.1D, (double) speed * dz * 0.005D));
            } else {
                this.waterAnimal.setSpeed(0.0F);
            }
        } else {
            super.tick();
        }
    }
}
