package net.liukrast.hns.world.level.block;

import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.GarageDoorBlockEntity;
import net.liukrast.hns.world.level.block.shape.HRShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GarageDoorBlock extends DoorBlock {
    public static final int HEIGHT = 3;
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    private static final HRShape SHAPE = new HRShape(box(0, 0, 0, 16, 16, 4));

    public GarageDoorBlock(Properties properties) {
        super(SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_DOOR_CLOSE, properties);
        registerDefaultState(defaultBlockState().setValue(LEFT, false).setValue(RIGHT, false));
    }

    @Override
    public void defineParts(Builder builder) {
        for (int y = 0; y < HEIGHT; y++) builder.define(0, y, 0);
    }

    @Override
    protected VoxelShape getClosedShape(BlockState state) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getMovingShape(Direction facing, int x, int y, float opening) {
        return HRShape.slab(facing, 0, 1, HEIGHT * opening - y, 4 / 16.0);
    }

    @Override
    protected DoorBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new GarageDoorBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LEFT, RIGHT);
    }

    private static Direction towards(BlockState state, BooleanProperty side) {
        Direction facing = state.getValue(FACING);
        return side == LEFT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    private static BooleanProperty opposite(BooleanProperty side) {
        return side == LEFT ? RIGHT : LEFT;
    }

    private boolean isSameLine(BlockState state, BlockState other) {
        return other.is(this) && other.getValue(FACING) == state.getValue(FACING) && getPartIndex(other) == getPartIndex(state);
    }

    @SuppressWarnings("deprecation")
    private @Nullable BlockPos next(LevelReader level, BlockPos pos, BooleanProperty side) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(this) || !state.getValue(side)) return null;
        BlockPos next = pos.relative(towards(state, side));
        if (!level.hasChunkAt(next)) return null;
        BlockState other = level.getBlockState(next);
        return isSameLine(state, other) && other.getValue(opposite(side)) ? next : null;
    }

    @Override
    public List<BlockPos> getControllers(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos first = getControllerPos(pos, state);
        for (BlockPos next = first; next != null; next = next(level, next, LEFT)) first = next;
        List<BlockPos> controllers = new ArrayList<>();
        for (BlockPos next = first; next != null; next = next(level, next, RIGHT)) controllers.add(next);
        return controllers;
    }

    @Override
    protected boolean isFullyLoaded(LevelReader level, BlockPos pos, BlockState state) {
        List<BlockPos> controllers = getControllers(level, pos, state);
        BlockState first = level.getBlockState(controllers.getFirst()), last = level.getBlockState(controllers.getLast());
        return first.is(this) && last.is(this) && !first.getValue(LEFT) && !last.getValue(RIGHT);
    }

    @Override
    public void setDoor(Level level, BlockPos pos, BlockState state, boolean open, boolean powered) {
        super.setDoor(level, pos, state, open, powered);
        if (!level.isClientSide) getDoors(level, pos, state).forEach(DoorBlockEntity::markChanged);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null || context.isSecondaryUseActive()) return state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState other = context.getLevel().getBlockState(context.getClickedPos().relative(direction));
            if (other.is(this) && isController(other) && other.getValue(FACING).getAxis() != direction.getAxis()) {
                return state.setValue(FACING, other.getValue(FACING));
            }
        }
        return state;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean extending = stack.is(asItem()) && hit.getDirection().getAxis() == state.getValue(FACING).getClockWise().getAxis();
        if (extending) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        BlockPos controller = getControllerPos(pos, state);
        DoorBlockEntity source = null;
        if (placer == null || !placer.isShiftKeyDown()) {
            for (BooleanProperty side : List.of(LEFT, RIGHT)) {
                DoorBlockEntity neighbor = connect(level, controller, side, placer);
                if (source == null) source = neighbor;
            }
        }
        if (source != null) copyToLine(level, source);
        updatePower(level, controller);
    }

    private @Nullable DoorBlockEntity connect(Level level, BlockPos pos, BooleanProperty side, @Nullable LivingEntity placer) {
        BlockState state = level.getBlockState(pos);
        BlockPos otherPos = pos.relative(towards(state, side));
        BlockState other = level.getBlockState(otherPos);
        if (!isSameLine(state, other) || !(level.getBlockEntity(otherPos) instanceof DoorBlockEntity door) || !door.canBeExtendedBy(placer)) return null;
        setSide(level, pos, side);
        setSide(level, otherPos, opposite(side));
        return door;
    }

    private void setSide(Level level, BlockPos controller, BooleanProperty side) {
        forEachElement(controller, level.getBlockState(controller), element ->
                level.setBlock(element, level.getBlockState(element).setValue(side, true), UPDATE_DOOR));
    }

    private void copyToLine(Level level, DoorBlockEntity source) {
        BlockState state = level.getBlockState(source.getBlockPos());
        getDoors(level, source.getBlockPos(), state).forEach(door -> door.copySettings(source));
        setDoor(level, source.getBlockPos(), state, state.getValue(OPEN), state.getValue(POWERED));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        for (BooleanProperty side : List.of(LEFT, RIGHT)) {
            if (state.getValue(side) && direction == towards(state, side) && !isSameLine(state, neighborState)) {
                state = state.setValue(side, false);
                level.scheduleTick(pos, this, 1);
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        List<DoorBlockEntity> doors = getDoors(level, pos, state);
        if (doors.isEmpty()) return;
        DoorBlockEntity newest = doors.stream().max(Comparator.comparingLong(DoorBlockEntity::getLastChange)).get();
        if (doors.stream().anyMatch(door -> door.getLastChange() != newest.getLastChange())) copyToLine(level, newest);
        updatePower(level, pos);
        super.tick(level.getBlockState(pos), level, pos, random);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        return mirror == Mirror.NONE ? mirrored : mirrored.setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
    }
}
