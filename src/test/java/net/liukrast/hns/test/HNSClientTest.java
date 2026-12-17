package net.liukrast.hns.test;

import com.mojang.logging.LogUtils;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.liukrast.hns.registry.HNSBlocks;
import net.liukrast.hns.world.level.block.DoorBlock;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.function.BiConsumer;

@Mod(value = HNSTest.MOD_ID, dist = Dist.CLIENT)
public class HNSClientTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Queue<Step> STEPS = new ArrayDeque<>();
    private static boolean started, walking;
    private static int wait = 60, failures;
    private static BlockPos origin;

    private record Step(int delay, Runnable action) {}

    public HNSClientTest() {
        if (Boolean.getBoolean("hns.autoTest")) NeoForge.EVENT_BUS.addListener(HNSClientTest::tick);
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    private static void tick(ClientTickEvent.Post event) {
        if (started) mc().options.keyUp.setDown(walking);
        if (mc().getOverlay() != null || --wait > 0) return;
        if (!started) {
            started = true;
            wait = 40;
            mc().options.pauseOnLostFocus = false;
            mc().options.hideGui = true;
            script();
            mc().createWorldOpenFlows().createFreshLevel("auto_test_" + System.currentTimeMillis(),
                    new LevelSettings("auto", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), null);
            return;
        }
        if (mc().player == null || mc().level == null) return;
        Step step = STEPS.poll();
        if (step == null) {
            LOGGER.info("AUTOTEST finished with {} failures", failures);
            mc().stop();
            return;
        }
        wait = step.delay;
        try {
            step.action.run();
        } catch (RuntimeException e) {
            failures++;
            LOGGER.error("AUTOTEST FAIL step crashed", e);
        }
    }

    private static void script() {
        step(15, () -> {
            origin = mc().player.blockPosition();
            onServer((level, player) -> {
                player.teleportTo(level, origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5, 0, -5);
                for (int x = -3; x <= 3; x++) placeGarage(level, player, origin.offset(x, 0, 6));
            });
        });
        step(5, () -> shot("1_closed"));
        step(8, () -> onServer((level, player) -> level.setBlockAndUpdate(origin.offset(-4, 0, 6), Blocks.REDSTONE_BLOCK.defaultBlockState())));
        step(20, () -> shot("2_moving"));
        step(5, () -> {
            check("client sees the whole line open", clientOpen(-3, 3), true);
            shot("3_open");
        });
        step(25, () -> onServer((level, player) -> level.removeBlock(origin.offset(-4, 0, 6), false)));
        step(10, () -> {
            check("client sees the whole line closed", clientOpen(-3, 3), false);
            onServer((level, player) -> player.setItemInHand(InteractionHand.MAIN_HAND, BlockNetItems.WRENCH.toStack()));
        });
        step(10, () -> use(origin.offset(2, 1, 6), Direction.NORTH));
        step(10, () -> {
            check("menu opened", mc().screen != null, true);
            click("Visual");
        });
        step(10, () -> click("Normal", 1));
        step(10, () -> click("Connected"));
        step(5, () -> shot("4_menu_visual"));
        step(10, () -> click("Security"));
        step(10, () -> click("Claim"));
        step(5, () -> shot("5_menu_security"));
        step(5, () -> {
            check("owner saved on all", serverDoors().stream().noneMatch(door -> door.getSettings().get("owner").get().equals(new java.util.UUID(0, 0))), true);
            var key = onServerGet(() -> serverDoors().getFirst().getOrCreateKey());
            check("client does not know the key", clientDoor(0).getSettings().get("key").get().equals(key), false);
            mc().screen.onClose();
        });
        step(10, () -> use(origin.offset(0, 1, 6), Direction.NORTH));
        step(5, () -> {
            shot("6_menu_warning");
            click("Hold to release");
            check("a click is not enough", serverDoors().getFirst().canConfigure(mc().player), true);
        });
        step(5, () -> mc().screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0));
        step(30, () -> shot("6_hold"));
        step(5, () -> {
            check("hold releases the owner", serverDoors().stream().allMatch(door -> door.getSettings().get("owner").get().equals(new java.util.UUID(0, 0))), true);
            mc().screen.onClose();
        });
        step(5, () -> shot("7_connected"));
        step(20, () -> onServer((level, player) -> {
            level.destroyBlock(origin.offset(0, 1, 6), false);
            player.setItemInHand(InteractionHand.MAIN_HAND, HNSBlocks.GARAGE_DOOR.toStack());
        }));
        step(5, () -> shot("8_split"));
        step(10, () -> onServer((level, player) -> player.teleportTo(level, origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 0, -5)));
        step(10, () -> {
            use(origin.offset(1, 2, 6), Direction.WEST);
        });
        step(10, () -> {
            check("placed from the side", mc().level.getBlockState(origin.offset(0, 2, 6)).is(HNSBlocks.GARAGE_DOOR), true);
            check("line joined", ((DoorBlock) HNSBlocks.GARAGE_DOOR.get()).getControllers(mc().level, origin.offset(0, 0, 6), mc().level.getBlockState(origin.offset(0, 0, 6))).size(), 7);
        });
        step(20, () -> onServer((level, player) -> {
            player.teleportTo(level, origin.getX() + 0.5, origin.getY(), origin.getZ() + 20.5, 0, -5);
            for (int x = -10; x <= 10; x++) placeGarage(level, player, origin.offset(x, 0, 40));
            place(level, player, HNSBlocks.LARGE_SPRUCE_DOOR.toStack(), origin.offset(-4, 0, 28));
            place(level, player, HNSBlocks.BLAST_DOOR.toStack(), origin.offset(3, 0, 28));
        }));
        step(5, () -> shot("9_other_doors"));
        step(40, () -> onServer((level, player) -> {
            level.setBlockAndUpdate(origin.offset(-4, 0, 29), Blocks.REDSTONE_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(origin.offset(3, 0, 29), Blocks.REDSTONE_BLOCK.defaultBlockState());
        }));
        step(5, () -> shot("10_other_doors_open"));
        step(20, () -> onServer((level, player) -> {
            player.teleportTo(level, origin.getX() - 9.5, origin.getY(), origin.getZ() + 37.5, 0, 0);
            player.setItemInHand(InteractionHand.MAIN_HAND, BlockNetItems.WRENCH.toStack());
        }));
        step(10, () -> use(origin.offset(-10, 1, 40), Direction.NORTH));
        step(5, () -> {
            check("menu opens at the end of a long line", mc().screen != null, true);
            shot("11_long_line");
            mc().screen.onClose();
        });
        step(10, () -> onServer((level, player) -> {
            player.teleportTo(level, origin.getX() + 0.5, origin.getY(), origin.getZ() + 4.5, 0, 0);
            var door = serverDoors().getFirst();
            door.getSettings().applyFromClient(player, "animation_duration", FloatTag.valueOf(4), level.registryAccess());
            door.getSettings().applyFromClient(player, "animation", StringTag.valueOf("slam"), level.registryAccess());
            door.onSettingsChanged();
        }));
        step(3, () -> {
            onServer((level, player) -> level.setBlockAndUpdate(origin.offset(-4, 0, 6), Blocks.REDSTONE_BLOCK.defaultBlockState()));
            walking = true;
        });
        step(5, () -> check("door blocks the player while it starts opening", mc().player.getZ() < origin.getZ() + 5.75, true));
        step(60, () -> shot("12_under_the_door"));
        step(5, () -> {
            walking = false;
            check("player passes when there is room", mc().player.getZ() > origin.getZ() + 6.5, true);
        });
        step(60, () -> onServer((level, player) -> player.teleportTo(level, origin.getX() + 0.5, origin.getY(), origin.getZ() + 6.1, 0, 0)));
        step(45, () -> onServer((level, player) -> level.removeBlock(origin.offset(-4, 0, 6), false)));
        step(3, () -> shot("13_slam_bounce"));
        step(50, () -> check("bounce", clientDoor(0).getOpening(0) < 0.2f, true));
        step(10, () -> {
            check("closing does not move the player", Math.abs(mc().player.getZ() - origin.getZ() - 6.1) < 0.01, true);
            walking = true;
        });
        step(5, () -> {
            walking = false;
            check("player can walk out", mc().player.getZ() > origin.getZ() + 6.6, true);
        });
    }

    private static void step(int delay, Runnable action) {
        STEPS.add(new Step(delay, action));
    }

    private static void placeGarage(ServerLevel level, ServerPlayer player, BlockPos pos) {
        place(level, player, HNSBlocks.GARAGE_DOOR.toStack(), pos);
    }

    private static void place(ServerLevel level, ServerPlayer player, ItemStack stack, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false));
    }

    private static void use(BlockPos pos, Direction face) {
        mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
    }

    private static void onServer(BiConsumer<ServerLevel, ServerPlayer> action) {
        var server = mc().getSingleplayerServer();
        server.executeBlocking(() -> action.accept(server.overworld(), server.getPlayerList().getPlayers().getFirst()));
    }

    private static <T> T onServerGet(java.util.function.Supplier<T> supplier) {
        var server = mc().getSingleplayerServer();
        return server.isSameThread() ? supplier.get() : server.submit(supplier).join();
    }

    private static List<DoorBlockEntity> serverDoors() {
        ServerLevel level = mc().getSingleplayerServer().overworld();
        return onServerGet(() -> {
            BlockPos pos = origin.offset(-3, 0, 6);
            return HNSBlocks.GARAGE_DOOR.get().getDoors(level, pos, level.getBlockState(pos));
        });
    }

    private static DoorBlockEntity clientDoor(int x) {
        return (DoorBlockEntity) mc().level.getBlockEntity(origin.offset(x, 0, 6));
    }

    private static boolean clientOpen(int from, int to) {
        boolean open = mc().level.getBlockState(origin.offset(from, 0, 6)).getValue(DoorBlock.OPEN);
        for (int x = from; x <= to; x++) for (int y = 0; y < 3; y++) {
            if (mc().level.getBlockState(origin.offset(x, y, 6)).getValue(DoorBlock.OPEN) != open) throw new IllegalStateException("Mixed line");
        }
        return open;
    }

    private static void check(String name, Object actual, Object expected) {
        if (Objects.equals(actual, expected)) LOGGER.info("AUTOTEST ok {}", name);
        else {
            failures++;
            LOGGER.error("AUTOTEST FAIL {}: expected {}, got {}", name, expected, actual);
        }
    }

    private static void shot(String name) {
        Screenshot.grab(mc().gameDirectory, name + ".png", mc().getMainRenderTarget(), message -> {});
    }

    private static void click(String text) {
        click(text, 0);
    }

    private static void click(String text, int index) {
        List<AbstractWidget> found = new ArrayList<>();
        collect(mc().screen, text, found);
        if (found.size() <= index) throw new IllegalStateException("No widget called " + text);
        AbstractWidget widget = found.get(index);
        double x = widget.getX() + widget.getWidth() / 2.0, y = widget.getY() + widget.getHeight() / 2.0;
        mc().screen.mouseClicked(x, y, 0);
        if (mc().screen != null) mc().screen.mouseReleased(x, y, 0);
    }

    private static void collect(ContainerEventHandler parent, String text, List<AbstractWidget> found) {
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget widget && !(child instanceof SettingRow<?>) && widget.getMessage().getString().equals(text)) found.add(widget);
            if (child instanceof ContainerEventHandler container) collect(container, text, found);
        }
    }
}
