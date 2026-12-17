package net.liukrast.hns.registry;

import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.BlastDoorBlock;
import net.liukrast.hns.world.level.block.GarageDoorBlock;
import net.liukrast.hns.world.level.block.LargeDoorBlock;
import net.liukrast.hns.world.level.item.GarageDoorItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;

public final class HNSBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HNSConstants.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HNSConstants.MOD_ID);

    public static final DeferredBlock<GarageDoorBlock> GARAGE_DOOR = BLOCKS.register("garage_door",
            () -> new GarageDoorBlock(properties(Blocks.IRON_DOOR)));
    public static final DeferredBlock<BlastDoorBlock> BLAST_DOOR = BLOCKS.register("blast_door",
            () -> new BlastDoorBlock(properties(Blocks.IRON_DOOR)));
    public static final DeferredBlock<LargeDoorBlock> LARGE_SPRUCE_DOOR = BLOCKS.register("large_spruce_door",
            () -> new LargeDoorBlock(SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.WOODEN_DOOR_CLOSE,
                    HNSConstants.id("textures/entity/large_spruce_door.png"), true, properties(Blocks.SPRUCE_PLANKS)));
    public static final DeferredBlock<LargeDoorBlock> LARGE_IRON_DOOR = BLOCKS.register("large_iron_door",
            () -> new LargeDoorBlock(SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_DOOR_CLOSE,
                    HNSConstants.id("textures/entity/large_iron_door.png"), false, properties(Blocks.IRON_BLOCK)));

    static {
        ITEMS.register("garage_door", () -> new GarageDoorItem(GARAGE_DOOR.get(), new Item.Properties()));
        ITEMS.registerSimpleBlockItem(BLAST_DOOR);
        ITEMS.registerSimpleBlockItem(LARGE_SPRUCE_DOOR);
        ITEMS.registerSimpleBlockItem(LARGE_IRON_DOOR);
    }

    private HNSBlocks() {}

    private static Properties properties(Block block) {
        return Properties.ofFullCopy(block).pushReaction(PushReaction.DESTROY);
    }

    public static Collection<? extends Block> all() {
        return BLOCKS.getEntries().stream().map(holder -> (Block) holder.get()).toList();
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
