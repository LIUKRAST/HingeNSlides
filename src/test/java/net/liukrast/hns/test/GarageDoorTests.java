package net.liukrast.hns.test;

import net.liukrast.hns.registry.HNSBlocks;
import net.liukrast.hns.registry.HNSDataComponentTypes;
import net.liukrast.hns.registry.HNSItems;
import net.liukrast.hns.world.level.block.DoorBlock;
import net.liukrast.hns.world.level.block.GarageDoorBlock;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.GarageDoorBlockEntity;
import net.liukrast.hns.world.level.block.setting.DoorAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Set;
import java.util.UUID;

@GameTestHolder(HNSTest.MOD_ID)
@PrefixGameTestTemplate(false)
public class GarageDoorTests {
    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setUUID(UUID.randomUUID());
        player.setYRot(180);
        return player;
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack, BlockPos pos, Direction face) {
        BlockPos absolute = helper.absolutePos(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(absolute), face, absolute, false)));
    }

    private static void place(GameTestHelper helper, Player player, int x) {
        helper.setBlock(new BlockPos(x, 0, 5), Blocks.STONE);
        use(helper, player, HNSBlocks.GARAGE_DOOR.toStack(), new BlockPos(x, 0, 5), Direction.UP);
    }

    private static BlockPos pos(int x, int y) {
        return new BlockPos(x, 1 + y, 5);
    }

    private static GarageDoorBlockEntity door(GameTestHelper helper, int x) {
        return helper.getBlockEntity(pos(x, 0));
    }

    private static void apply(GameTestHelper helper, Player player, DoorBlockEntity door, String key, Tag value) {
        if (door.canConfigure(player) && door.getSettings().applyFromClient(player, key, value, helper.getLevel().registryAccess())) door.onSettingsChanged();
    }

    private static Tag uuid(UUID id) {
        return UUIDUtil.CODEC.encodeStart(NbtOps.INSTANCE, id).getOrThrow();
    }

    private static void open(GameTestHelper helper, int from, int to, boolean open) {
        for (int x = from; x <= to; x++) for (int y = 0; y < 3; y++) helper.assertBlockProperty(pos(x, y), DoorBlock.OPEN, open);
    }

    private static int lineSize(GameTestHelper helper, int x) {
        BlockPos pos = helper.absolutePos(pos(x, 0));
        BlockState state = helper.getLevel().getBlockState(pos);
        return ((GarageDoorBlock) state.getBlock()).getControllers(helper.getLevel(), pos, state).size();
    }

    private static void check(GameTestHelper helper, Object actual, Object expected, String what) {
        helper.assertTrue(expected.equals(actual), what + ": expected " + expected + ", got " + actual);
    }

    @GameTest(template = "empty")
    public static void redstoneMovesTheWholeLine(GameTestHelper helper) {
        Player player = player(helper);
        for (int x = 1; x <= 7; x++) place(helper, player, x);
        check(helper, lineSize(helper, 4), 7, "line");
        helper.setBlock(pos(8, 2), Blocks.REDSTONE_BLOCK);
        open(helper, 1, 7, true);
        helper.setBlock(pos(8, 2), Blocks.AIR);
        open(helper, 1, 7, false);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void settingsAreShared(GameTestHelper helper) {
        Player player = player(helper);
        for (int x = 1; x <= 4; x++) place(helper, player, x);
        apply(helper, player, door(helper, 3), "color", IntTag.valueOf(0x123456));
        for (int x = 1; x <= 4; x++) check(helper, door(helper, x).getColor(), 0x123456, "color " + x);
        place(helper, player, 5);
        check(helper, door(helper, 5).getColor(), 0x123456, "new column");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void handOpensTheWholeLine(GameTestHelper helper) {
        Player player = player(helper);
        for (int x = 1; x <= 4; x++) place(helper, player, x);
        apply(helper, player, door(helper, 1), "manual", ByteTag.valueOf(true));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(pos(4, 2), player);
        open(helper, 1, 4, true);
        helper.useBlock(pos(1, 1), player);
        open(helper, 1, 4, false);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void breakingSplitsTheLine(GameTestHelper helper) {
        Player player = player(helper);
        for (int x = 1; x <= 5; x++) place(helper, player, x);
        helper.setBlock(pos(6, 0), Blocks.REDSTONE_BLOCK);
        open(helper, 1, 5, true);
        helper.setBlock(pos(3, 1), Blocks.AIR);
        for (int y = 0; y < 3; y++) helper.assertBlockPresent(Blocks.AIR, pos(3, y));
        check(helper, lineSize(helper, 1), 2, "left line");
        check(helper, lineSize(helper, 5), 2, "right line");
        helper.runAfterDelay(3, () -> {
            open(helper, 1, 2, false);
            open(helper, 4, 5, true);
            place(helper, player, 3);
            check(helper, lineSize(helper, 1), 5, "joined line");
            open(helper, 1, 5, true);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void clickingTheSideExtendsFromTheBottom(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 2);
        use(helper, player, HNSBlocks.GARAGE_DOOR.toStack(), pos(2, 2), Direction.EAST);
        check(helper, lineSize(helper, 3), 2, "line");
        player.setYRot(90);
        use(helper, player, HNSBlocks.GARAGE_DOOR.toStack(), pos(3, 1), Direction.EAST);
        check(helper, lineSize(helper, 4), 3, "line placed while looking away");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sneakingKeepsDoorsApart(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        player.setShiftKeyDown(true);
        place(helper, player, 2);
        check(helper, lineSize(helper, 1), 1, "first");
        check(helper, lineSize(helper, 2), 1, "second");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void strangersCannotExtendOrBind(GameTestHelper helper) {
        Player owner = player(helper), stranger = player(helper);
        place(helper, owner, 1);
        place(helper, owner, 2);
        apply(helper, owner, door(helper, 1), "owner", uuid(owner.getUUID()));
        check(helper, door(helper, 2).canConfigure(stranger), false, "stranger can configure");
        check(helper, door(helper, 2).canConfigure(owner), true, "owner can configure");
        place(helper, stranger, 3);
        check(helper, lineSize(helper, 2), 2, "line after stranger");

        stranger.setShiftKeyDown(true);
        ItemStack stolen = HNSItems.KEY.toStack();
        use(helper, stranger, stolen, pos(1, 0), Direction.NORTH);
        check(helper, stolen.getOrDefault(HNSDataComponentTypes.KEY_IDS, Set.of()).size(), 0, "stranger keys");

        owner.setShiftKeyDown(true);
        ItemStack key = HNSItems.KEY.toStack();
        use(helper, owner, key, pos(1, 0), Direction.NORTH);
        check(helper, door(helper, 2).opensWith(key), true, "key works on the other column");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void lockedDoorNeedsTheKey(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        place(helper, player, 2);
        apply(helper, player, door(helper, 1), "manual", ByteTag.valueOf(true));
        player.setShiftKeyDown(true);
        ItemStack key = HNSItems.KEY.toStack();
        use(helper, player, key, pos(1, 0), Direction.NORTH);
        player.setShiftKeyDown(false);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(pos(2, 1), player);
        open(helper, 1, 2, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, key);
        helper.useBlock(pos(2, 1), player);
        open(helper, 1, 2, true);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void clientsNeverReceiveSecrets(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        GarageDoorBlockEntity door = door(helper, 1);
        String key = door.getOrCreateKey().toString();
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = door.getUpdateTag(registries);
        check(helper, tag.getAllKeys(), Set.of("Manual", "Sensor", "AnimationDuration", "Animation", "Texture", "Color", "Locked"), "synced data");
        check(helper, door.getSettings().valuesFor(player, registries).get("key").equals(uuid(UUID.fromString(key))), false, "key sent");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void survivesSavingAndLoading(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        GarageDoorBlockEntity door = door(helper, 1);
        UUID key = door.getOrCreateKey();
        var registries = helper.getLevel().registryAccess();
        GarageDoorBlockEntity copy = new GarageDoorBlockEntity(door.getBlockPos(), door.getBlockState());
        copy.loadWithComponents(door.saveWithoutMetadata(registries), registries);
        check(helper, copy.getOrCreateKey(), key, "key");
        check(helper, copy.getLastChange(), door.getLastChange(), "last change");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void outdatedColumnsCatchUp(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        place(helper, player, 2);
        GarageDoorBlockEntity outdated = door(helper, 2);
        CompoundTag old = outdated.saveWithoutMetadata(helper.getLevel().registryAccess());
        helper.runAfterDelay(2, () -> {
            apply(helper, player, door(helper, 1), "color", IntTag.valueOf(0xABCDEF));
            outdated.loadWithComponents(old, helper.getLevel().registryAccess());
            check(helper, outdated.getColor(), 0xFFFFFF, "outdated color");
            outdated.onLoad();
        });
        helper.runAfterDelay(5, () -> {
            check(helper, outdated.getColor(), 0xABCDEF, "color after loading");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void otherDoorsStillWork(GameTestHelper helper) {
        Player player = player(helper);
        for (int x = 2; x <= 7; x++) helper.setBlock(new BlockPos(x, 0, 5), Blocks.STONE);
        use(helper, player, HNSBlocks.BLAST_DOOR.toStack(), new BlockPos(4, 0, 5), Direction.UP);
        helper.assertBlockPresent(HNSBlocks.BLAST_DOOR.get(), pos(4, 2));
        helper.setBlock(new BlockPos(4, 1, 6), Blocks.REDSTONE_BLOCK);
        helper.assertBlockProperty(pos(4, 2), DoorBlock.OPEN, true);
        helper.setBlock(pos(4, 0), Blocks.AIR);
        for (int x = 1; x <= 8; x++) for (int y = 0; y < 3; y++) helper.assertBlockPresent(Blocks.AIR, pos(x, y));
        helper.succeed();
    }

    private static void redstone(GameTestHelper helper, boolean on) {
        helper.setBlock(pos(0, 0), on ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
    }

    private static VoxelShape collision(GameTestHelper helper, BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        return helper.getLevel().getBlockState(absolute).getCollisionShape(helper.getLevel(), absolute, CollisionContext.empty());
    }

    @GameTest(template = "empty")
    public static void collisionFollowsTheDoor(GameTestHelper helper) {
        place(helper, player(helper), 1);
        redstone(helper, true);
        check(helper, collision(helper, pos(1, 0)).isEmpty(), false, "passage at the start");
        helper.runAfterDelay(10, () -> {
            float opening = door(helper, 1).getOpening(0);
            helper.assertTrue(opening > 0.35f && opening < 0.65f, "half way, got " + opening);
            check(helper, collision(helper, pos(1, 0)).isEmpty(), true, "bottom free");
            check(helper, collision(helper, pos(1, 2)).isEmpty(), false, "top free");
            redstone(helper, false);
            helper.assertTrue(Math.abs(door(helper, 1).getOpening(0) - opening) < 0.01f, "jump when reversing");
        });
        helper.runAfterDelay(35, () -> {
            check(helper, door(helper, 1).isMoving(), false, "still moving");
            check(helper, collision(helper, pos(1, 0)).isEmpty(), false, "passage when closed");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void leavesOnlyWidenTheGap(GameTestHelper helper) {
        for (int x = 1; x <= 8; x++) helper.setBlock(new BlockPos(x, 0, 5), Blocks.STONE);
        use(helper, player(helper), HNSBlocks.BLAST_DOOR.toStack(), new BlockPos(4, 0, 5), Direction.UP);
        helper.setBlock(new BlockPos(4, 1, 6), Blocks.REDSTONE_BLOCK);
        double[] last = {Double.MAX_VALUE};
        for (int delay = 1; delay < 100; delay += 7) helper.runAfterDelay(delay, () -> {
            double solid = 0;
            for (int x = 0; x <= 9; x++) {
                VoxelShape shape = collision(helper, pos(x, 0));
                if (shape.isEmpty()) continue;
                check(helper, helper.getBlockState(pos(x, 0)).is(HNSBlocks.BLAST_DOOR.get()), true, "only door blocks are solid");
                AABB box = shape.bounds();
                helper.assertTrue(box.minX >= 0 && box.maxX <= 1 && box.minZ >= 0 && box.maxZ <= 1, "collision out of its block");
                solid += box.getXsize();
            }
            helper.assertTrue(solid <= last[0], "gap got smaller");
            last[0] = solid;
        });
        helper.runAfterDelay(105, () -> {
            check(helper, collision(helper, pos(4, 0)).isEmpty(), true, "open");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void animationsEndWhereTheyShould(GameTestHelper helper) {
        for (DoorAnimation animation : DoorAnimation.values()) for (boolean open : new boolean[]{true, false}) {
            helper.assertTrue(Math.abs(animation.ease(open, 1) - 1) < 1e-4, animation + " end");
            for (float time = 0; time <= 1; time += 0.01f) {
                float value = animation.ease(open, time);
                helper.assertTrue(value >= 0 && value <= 1.0001f, animation + " out of range");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sensorWaitsForTheWayToBeFree(GameTestHelper helper) {
        Player player = player(helper);
        place(helper, player, 1);
        place(helper, player, 2);
        apply(helper, player, door(helper, 1), "sensor", ByteTag.valueOf(true));
        redstone(helper, true);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, pos(2, 0));
        helper.runAfterDelay(25, () -> {
            redstone(helper, false);
            open(helper, 1, 2, true);
        });
        helper.runAfterDelay(40, () -> {
            open(helper, 1, 2, true);
            cow.discard();
        });
        helper.runAfterDelay(50, () -> {
            open(helper, 1, 2, false);
            helper.spawnWithNoFreeWill(EntityType.COW, pos(1, 0));
        });
        helper.runAfterDelay(54, () -> {
            open(helper, 1, 2, true);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void withoutSensorNobodyIsPushed(GameTestHelper helper) {
        place(helper, player(helper), 1);
        redstone(helper, true);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, pos(1, 0));
        Vec3 before = cow.position();
        float health = cow.getHealth();
        helper.runAfterDelay(25, () -> redstone(helper, false));
        helper.runAfterDelay(60, () -> {
            open(helper, 1, 1, false);
            check(helper, cow.position(), before, "position");
            check(helper, cow.getHealth(), health, "health");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void coOwnersNeedAnOwner(GameTestHelper helper) {
        Player owner = player(helper), friend = player(helper);
        place(helper, owner, 1);
        GarageDoorBlockEntity door = door(helper, 1);
        var registries = helper.getLevel().registryAccess();
        check(helper, door.getSettings().valuesFor(owner, registries).contains("co_owners"), false, "visible without owner");
        apply(helper, owner, door, "owner", uuid(owner.getUUID()));
        check(helper, door.getSettings().valuesFor(owner, registries).contains("co_owners"), true, "visible with owner");
        ListTag friends = new ListTag();
        friends.add(uuid(friend.getUUID()));
        apply(helper, owner, door, "co_owners", friends);
        check(helper, door.canConfigure(friend), true, "friend");
        apply(helper, owner, door, "owner", uuid(new UUID(0, 0)));
        Player next = player(helper);
        apply(helper, next, door, "owner", uuid(next.getUUID()));
        check(helper, door.canConfigure(next), true, "new owner");
        check(helper, door.canConfigure(friend), false, "old friend");
        helper.succeed();
    }
}
