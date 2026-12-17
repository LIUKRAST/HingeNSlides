package net.liukrast.hns.registry;

import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.entity.BlastDoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.GarageDoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.LargeDoorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HNSBlockEntityTypes {
    private static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, HNSConstants.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GarageDoorBlockEntity>> GARAGE_DOOR = REGISTER.register("garage_door",
            () -> BlockEntityType.Builder.of(GarageDoorBlockEntity::new, HNSBlocks.GARAGE_DOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastDoorBlockEntity>> BLAST_DOOR = REGISTER.register("blast_door",
            () -> BlockEntityType.Builder.of(BlastDoorBlockEntity::new, HNSBlocks.BLAST_DOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeDoorBlockEntity>> LARGE_DOOR = REGISTER.register("large_door",
            () -> BlockEntityType.Builder.of(LargeDoorBlockEntity::new, HNSBlocks.LARGE_SPRUCE_DOOR.get(), HNSBlocks.LARGE_IRON_DOOR.get()).build(null));

    private HNSBlockEntityTypes() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
