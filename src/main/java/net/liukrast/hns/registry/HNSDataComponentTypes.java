package net.liukrast.hns.registry;

import net.liukrast.hns.HNSConstants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class HNSDataComponentTypes {
    private static final DeferredRegister<DataComponentType<?>> REGISTER = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HNSConstants.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Set<UUID>>> KEY_IDS = REGISTER.register("key_ids",
            () -> DataComponentType.<Set<UUID>>builder().persistent(UUIDUtil.CODEC.listOf().xmap(Set::copyOf, List::copyOf)).build());

    private HNSDataComponentTypes() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
