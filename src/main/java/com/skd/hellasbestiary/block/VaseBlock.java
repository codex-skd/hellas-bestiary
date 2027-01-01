package com.skd.hellasbestiary.block;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.blockentity.VaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VaseBlock extends HorizontalDirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {

    public static final MapCodec<VaseBlock> CODEC = simpleCodec(VaseBlock::new);

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape BODY = Shapes.or(
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D),
            Block.box(6.0D, 8.0D, 6.0D, 10.0D, 10.0D, 10.0D),
            Shapes.joinUnoptimized(
                    Block.box(5.0D, 10.0D, 5.0D, 11.0D, 11.0D, 11.0D),
                    Block.box(6.0D, 10.0D, 6.0D, 10.0D, 11.0D, 10.0D), BooleanOp.ONLY_FIRST));

    protected static final VoxelShape HANDLE_Z = Shapes.or(
            Shapes.joinUnoptimized(
                    Block.box(12.0D, 1.0D, 7.0D, 14.0D, 7.0D, 9.0D),
                    Block.box(12.0D, 2.0D, 7.0D, 13.0D, 6.0D, 9.0D),
                    BooleanOp.ONLY_FIRST),
            Shapes.joinUnoptimized(
                    Block.box(2.0D, 1.0D, 7.0D, 4.0D, 7.0D, 9.0D),
                    Block.box(3.0D, 2.0D, 7.0D, 4.0D, 6.0D, 9.0D),
                    BooleanOp.ONLY_FIRST));

    protected static final VoxelShape HANDLE_X = Shapes.or(
            Shapes.joinUnoptimized(
                    Block.box(7.0D, 1.0D, 2.0D, 9.0D, 7.0D, 4.0D),
                    Block.box(7.0D, 2.0D, 3.0D, 9.0D, 6.0D, 4.0D),
                    BooleanOp.ONLY_FIRST),
            Shapes.joinUnoptimized(
                    Block.box(7.0D, 1.0D, 12.0D, 9.0D, 7.0D, 14.0D),
                    Block.box(7.0D, 2.0D, 12.0D, 9.0D, 6.0D, 13.0D),
                    BooleanOp.ONLY_FIRST));

    protected static final VoxelShape SHAPE_X = Shapes.joinUnoptimized(BODY, HANDLE_X, BooleanOp.OR);
    protected static final VoxelShape SHAPE_Z = Shapes.joinUnoptimized(BODY, HANDLE_Z, BooleanOp.OR);

    public VaseBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState().setValue(WATERLOGGED, fluid.is(FluidTags.WATER)).setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn,
                                     BlockPos currentPos, BlockPos facingPos) {
        if (stateIn.getValue(WATERLOGGED)) {
            worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
        }
        return stateIn;
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos,
                                              final Player player, final InteractionHand hand, final BlockHitResult hit) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        // item / inventory interaction
        if (blockEntity instanceof VaseBlockEntity vaseBlockEntity) {
            final ItemStack teStack = vaseBlockEntity.getItem(0);
            if (teStack.isEmpty()) {
                // attempt to add item to inventory
                if (!stack.isEmpty()) {
                    vaseBlockEntity.setItem(0, stack.copy());
                    // remove from player
                    player.setItemInHand(hand, ItemStack.EMPTY);
                }
            } else if (player.isShiftKeyDown()) {
                // attempt to drop item from inventory
                dropStoredItem(level, player, vaseBlockEntity);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof VaseBlockEntity vaseBlockEntity) {
            if (!vaseBlockEntity.getItem(0).isEmpty()) {
                dropStoredItem(level, player, vaseBlockEntity);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    private static void dropStoredItem(final Level level, final Player player, final VaseBlockEntity vaseBlockEntity) {
        final ItemEntity dropItem = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), vaseBlockEntity.removeItemNoUpdate(0));
        dropItem.setPickUpDelay(0);
        level.addFreshEntity(dropItem);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            // drop items from inventory
            BlockEntity tileentity = level.getBlockEntity(pos);
            if (!level.isClientSide() && tileentity instanceof VaseBlockEntity vaseBlockEntity) {
                vaseBlockEntity.dropAllItems();
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter worldIn, final BlockPos pos, final CollisionContext cxt) {
        return (state.getValue(FACING).getAxis() == Direction.Axis.X) ? SHAPE_X : SHAPE_Z;
    }

    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return HBRegistry.BlockEntityReg.VASE.get().create(pos, state);
    }

    // Comparator methods

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level worldIn, BlockPos pos) {
        final BlockEntity blockEntity = worldIn.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            return AbstractContainerMenu.getRedstoneSignalFromContainer(container);
        }
        return 0;
    }
}
