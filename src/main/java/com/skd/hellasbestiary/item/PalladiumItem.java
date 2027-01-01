package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Palladium;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PalladiumItem extends Item {

    public PalladiumItem(final Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Direction direction = context.getClickedFace();
        if (direction == Direction.DOWN) {
            return InteractionResult.FAIL;
        }
        final Level world = context.getLevel();
        final BlockPlaceContext blockItemUseContext = new BlockPlaceContext(context);
        final BlockPos blockpos = blockItemUseContext.getClickedPos();
        final ItemStack itemstack = context.getItemInHand();
        final Vec3 vector3d = Vec3.atBottomCenterOf(blockpos);
        final AABB aabb = HBRegistry.EntityReg.PALLADIUM.get().getDimensions().makeBoundingBox(vector3d.x(), vector3d.y(), vector3d.z());
        if (world.noCollision(aabb) && world.getEntities(null, aabb).isEmpty()) {
            if (world instanceof final ServerLevel serverLevel) {
                final Palladium palladium = Palladium.createPalladium(world, blockpos, context.getHorizontalDirection().getOpposite());
                if (palladium == null) {
                    return InteractionResult.FAIL;
                }
                serverLevel.addFreshEntity(palladium);
                world.playSound(null, palladium.getX(), palladium.getY(), palladium.getZ(), SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
                context.getPlayer().gameEvent(GameEvent.ENTITY_PLACE);
            }
            itemstack.shrink(1);
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        return InteractionResult.FAIL;
    }
}
