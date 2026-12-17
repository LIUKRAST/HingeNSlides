package net.liukrast.hns.world.level.block;

import net.liukrast.blocknet.api.BlockNetBlock;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.liukrast.multipart.block.AbstractFacingMultipartBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class DoorBlock extends AbstractFacingMultipartBlock implements EntityBlock, LiquidBlockContainer, BlockNetBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int SENSOR_RETRY = 5;
    protected static final int UPDATE_DOOR = UPDATE_CLIENTS | UPDATE_IMMEDIATE;

    private final SoundEvent openSound, closeSound;

    protected DoorBlock(SoundEvent openSound, SoundEvent closeSound, Properties properties) {
        super(properties.dynamicShape());
        this.openSound = openSound;
        this.closeSound = closeSound;
        registerDefaultState(defaultBlockState().setValue(OPEN, false).setValue(POWERED, false));
    }

    protected abstract VoxelShape getClosedShape(BlockState state);

    protected abstract VoxelShape getMovingShape(Direction facing, int x, int y, float opening);

    protected abstract DoorBlockEntity createBlockEntity(BlockPos pos, BlockState state);

    public List<BlockPos> getControllers(LevelReader level, BlockPos pos, BlockState state) {
        return List.of(getControllerPos(pos, state));
    }

    public final List<DoorBlockEntity> getDoors(LevelReader level, BlockPos pos, BlockState state) {
        List<DoorBlockEntity> doors = new ArrayList<>();
        for (BlockPos controller : getControllers(level, pos, state)) {
            if (level.getBlockEntity(controller) instanceof DoorBlockEntity door) doors.add(door);
        }
        return doors;
    }

    public final List<BlockPos> getElements(LevelReader level, BlockPos pos, BlockState state) {
        List<BlockPos> elements = new ArrayList<>();
        for (BlockPos controller : getControllers(level, pos, state)) {
            forEachElement(controller, level.getBlockState(controller), element -> {
                if (level.getBlockState(element).is(this)) elements.add(element);
            });
        }
        return elements;
    }

    @Override
    public BlockPos getSettingsPos(LevelReader level, BlockPos pos, BlockState state) {
        return getControllers(level, pos, state).getFirst();
    }

    public void setDoor(Level level, BlockPos pos, BlockState state, boolean open, boolean powered) {
        for (BlockPos element : getElements(level, pos, state)) {
            level.setBlock(element, level.getBlockState(element).setValue(OPEN, open).setValue(POWERED, powered), UPDATE_DOOR);
        }
    }

    private void playEffects(@Nullable Player player, Level level, BlockPos pos, boolean open) {
        level.playSound(player, pos, open ? openSound : closeSound, SoundSource.BLOCKS, 1, level.getRandom().nextFloat() * 0.1f + 0.9f);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(getControllerPos(pos, state)) instanceof DoorBlockEntity door) || !door.isManual()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (door.isLocked()) {
            if (level.isClientSide) return ItemInteractionResult.SUCCESS;
            if (!door.opensWith(stack)) {
                player.displayClientMessage(Component.translatable("message." + HNSConstants.MOD_ID + ".door.locked"), true);
                return ItemInteractionResult.CONSUME;
            }
        }
        boolean open = !state.getValue(OPEN);
        operate(level, pos, state, open, state.getValue(POWERED), door.isLocked() ? null : player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (neighborBlock != this) updatePower(level, pos);
    }

    public void updatePower(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (level.isClientSide || !state.is(this)) return;
        if (!(level.getBlockEntity(getControllerPos(pos, state)) instanceof DoorBlockEntity door) || !door.usesRedstone()) return;
        boolean powered = getElements(level, pos, state).stream().anyMatch(level::hasNeighborSignal);
        if (powered == state.getValue(POWERED) || !powered && !isFullyLoaded(level, pos, state)) return;
        operate(level, pos, state, powered, powered, null);
    }

    private void operate(Level level, BlockPos pos, BlockState state, boolean open, boolean powered, @Nullable Player player) {
        List<DoorBlockEntity> doors = getDoors(level, pos, state);
        if (doors.isEmpty()) return;
        boolean sensor = doors.getFirst().hasSensor();
        boolean blocked = !open && sensor && isObstructed(level, pos, state);
        boolean target = open || blocked;
        if (target != state.getValue(OPEN)) playEffects(player, level, pos, target);
        setDoor(level, pos, state, target, powered);
        if (level.isClientSide) return;
        doors.forEach(door -> door.setWaitingToClose(blocked));
        if (!open && sensor) level.scheduleTick(doors.getFirst().getBlockPos(), this, blocked ? SENSOR_RETRY : 1);
    }

    private boolean isObstructed(Level level, BlockPos pos, BlockState state) {
        AABB area = null;
        for (BlockPos element : getElements(level, pos, state)) {
            AABB box = getClosedShape(state).bounds().move(element);
            area = area == null ? box : area.minmax(box);
        }
        return area != null && !level.getEntities((Entity) null, area.deflate(0.01), entity -> entity.blocksBuilding && !entity.isSpectator()).isEmpty();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        List<DoorBlockEntity> doors = getDoors(level, pos, state);
        if (doors.isEmpty()) return;
        boolean open = state.getValue(OPEN);
        if (open && doors.stream().anyMatch(DoorBlockEntity::isWaitingToClose)) operate(level, pos, state, false, state.getValue(POWERED), null);
        DoorBlockEntity first = doors.getFirst();
        if (open || !first.hasSensor() || !first.isMoving()) return;
        if (isObstructed(level, pos, state)) operate(level, pos, state, false, state.getValue(POWERED), null);
        else level.scheduleTick(first.getBlockPos(), this, 1);
    }

    protected boolean isFullyLoaded(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (newState.is(this) || level.isClientSide) return;
        BlockPos controller = getControllerPos(pos, state);
        forEachElement(pos, state, element -> {
            BlockState other = level.getBlockState(element);
            if (!element.equals(pos) && other.is(this) && getControllerPos(element, other).equals(controller)) {
                level.destroyBlock(element, false);
            }
        });
    }

    @Override
    public @Nullable DoorBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isController(state) ? createBlockEntity(pos, state) : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getClosedShape(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        DoorBlockEntity door = getMovingDoor(state, level, pos);
        if (door == null) return state.getValue(OPEN) ? Shapes.empty() : getClosedShape(state);
        BlockPos part = getPositions().get(getPartIndex(state));
        return getMovingShape(state.getValue(FACING), part.getX(), part.getY(), door.getOpening(0));
    }

    @SuppressWarnings("deprecation")
    private @Nullable DoorBlockEntity getMovingDoor(BlockState state, BlockGetter level, BlockPos pos) {
        BlockPos controller = getControllerPos(pos, state);
        if (level instanceof LevelReader reader && !reader.hasChunkAt(controller)) return null;
        return level.getBlockEntity(controller) instanceof DoorBlockEntity door && door.isMoving() ? door : null;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type != PathComputationType.WATER && state.getValue(OPEN);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN, POWERED);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }
}
