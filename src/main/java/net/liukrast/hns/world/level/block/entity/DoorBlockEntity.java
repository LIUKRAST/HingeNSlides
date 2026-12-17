package net.liukrast.hns.world.level.block.entity;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.api.setting.BooleanSetting;
import net.liukrast.blocknet.api.setting.EnumSetting;
import net.liukrast.blocknet.api.setting.FloatSetting;
import net.liukrast.hns.registry.HNSDataComponentTypes;
import net.liukrast.hns.world.level.block.DoorBlock;
import net.liukrast.hns.world.level.block.setting.CoOwnersSetting;
import net.liukrast.hns.world.level.block.setting.DoorAnimation;
import net.liukrast.hns.world.level.block.setting.HNSCategories;
import net.liukrast.hns.world.level.block.setting.KeySetting;
import net.liukrast.hns.world.level.block.setting.OwnerSetting;
import net.liukrast.hns.world.level.block.setting.RedstoneSetting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public abstract class DoorBlockEntity extends BlockEntity implements BlockNetConfigurable {
    private static final String LAST_CHANGE = "LastChange";
    private static final String LOCKED = "Locked";
    private static final String WAITING = "WaitingToClose";

    private final BlockNetSettings settings = new BlockNetSettings();
    private final List<BlockNetSetting<?>> synced = new ArrayList<>();

    private final BooleanSetting manual;
    private final RedstoneSetting redstone;
    private final BooleanSetting sensor;
    private final OwnerSetting owner;
    private final CoOwnersSetting coOwners;
    private final KeySetting key;
    private final FloatSetting duration;
    private final EnumSetting<DoorAnimation> animation;

    private long lastChange;
    private boolean lockedOnClient;
    private boolean waitingToClose;
    private long moveStart;
    private float moveTicks, moveFrom;
    private DoorAnimation moveAnimation = DoorAnimation.NORMAL;

    protected DoorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean manual, float duration) {
        super(type, pos, state);
        this.manual = addSynced("manual", new BooleanSetting(HNSCategories.BEHAVIOUR, manual));
        this.redstone = settings.add("redstone", new RedstoneSetting(true));
        this.sensor = addSynced("sensor", new BooleanSetting(HNSCategories.BEHAVIOUR, false));
        this.owner = settings.add("owner", new OwnerSetting());
        this.coOwners = settings.add("co_owners", new CoOwnersSetting(owner));
        this.key = settings.add("key", new KeySetting());
        this.duration = addSynced("animation_duration", new FloatSetting(HNSCategories.VISUAL, duration, 0, 10, 0.25f));
        this.animation = addSynced("animation", new EnumSetting<>(HNSCategories.VISUAL, DoorAnimation.NORMAL));
    }

    protected final <S extends BlockNetSetting<?>> S addSynced(String key, S setting) {
        synced.add(setting);
        return settings.add(key, setting);
    }

    public boolean isManual() {
        return manual.get();
    }

    public boolean usesRedstone() {
        return redstone.get();
    }

    public boolean hasSensor() {
        return sensor.get();
    }

    public boolean isWaitingToClose() {
        return waitingToClose;
    }

    public void setWaitingToClose(boolean waiting) {
        if (waitingToClose == waiting) return;
        waitingToClose = waiting;
        setChanged();
    }

    public long getLastChange() {
        return lastChange;
    }

    public boolean isLocked() {
        return level != null && level.isClientSide ? lockedOnClient : key.isPresent();
    }

    public boolean opensWith(ItemStack stack) {
        return stack.getOrDefault(HNSDataComponentTypes.KEY_IDS, Set.of()).contains(key.get());
    }

    public UUID getOrCreateKey() {
        if (!key.isPresent()) {
            key.set(UUID.randomUUID());
            onSettingsChanged();
        }
        return key.get();
    }

    public boolean canBeExtendedBy(@Nullable LivingEntity placer) {
        return placer instanceof Player player ? canConfigure(player) : !owner.isPresent();
    }

    public void copySettings(DoorBlockEntity source) {
        if (source == this || level == null) return;
        CompoundTag tag = new CompoundTag();
        source.settings.save(tag, level.registryAccess());
        settings.load(tag, level.registryAccess());
        sync();
    }

    public void markChanged() {
        if (level == null) return;
        lastChange = level.getGameTime();
        setChanged();
    }

    private void sync() {
        markChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private List<DoorBlockEntity> getLine() {
        return level != null && getBlockState().getBlock() instanceof DoorBlock block ? block.getDoors(level, worldPosition, getBlockState()) : List.of(this);
    }

    @Override
    public BlockNetSettings getSettings() {
        return settings;
    }

    @Override
    public void onSettingsChanged() {
        if (!owner.isPresent()) coOwners.set(List.of());
        sync();
        getLine().forEach(door -> door.copySettings(this));
        if (getBlockState().getBlock() instanceof DoorBlock block) block.updatePower(level, worldPosition);
    }

    @Override
    public boolean canConfigure(Player player) {
        return !owner.isPresent() || owner.isOwner(player) || coOwners.get().contains(player.getUUID());
    }

    @Override
    public boolean canReach(Player player) {
        return level != null && getBlockState().getBlock() instanceof DoorBlock block
                && block.getElements(level, worldPosition, getBlockState()).stream().anyMatch(pos -> player.canInteractWithBlock(pos, EXTRA_REACH));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (waitingToClose && level != null && !level.isClientSide) level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        boolean open = state.getValue(DoorBlock.OPEN);
        if (level != null && open != getBlockState().getValue(DoorBlock.OPEN)) {
            moveFrom = getOpening(0);
            moveStart = level.getGameTime();
            moveAnimation = animation.get();
            moveTicks = moveAnimation == DoorAnimation.VANILLA ? 0 : duration.get() * 20 * Math.abs((open ? 1 : 0) - moveFrom);
        }
        super.setBlockState(state);
    }

    public boolean isMoving() {
        return level != null && level.getGameTime() - moveStart < moveTicks;
    }

    public float getOpening(float partialTick) {
        boolean open = getBlockState().getValue(DoorBlock.OPEN);
        float target = open ? 1 : 0;
        float time = level == null ? moveTicks : level.getGameTime() - moveStart + partialTick;
        return time >= moveTicks ? target : Mth.lerp(moveAnimation.ease(open, Math.max(0, time / moveTicks)), moveFrom, target);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        settings.save(tag, registries);
        tag.putLong(LAST_CHANGE, lastChange);
        tag.putBoolean(WAITING, waitingToClose);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag, registries);
        lastChange = tag.getLong(LAST_CHANGE);
        waitingToClose = tag.getBoolean(WAITING);
        lockedOnClient = tag.getBoolean(LOCKED);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        settings.save(tag, registries, synced);
        tag.putBoolean(LOCKED, key.isPresent());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
