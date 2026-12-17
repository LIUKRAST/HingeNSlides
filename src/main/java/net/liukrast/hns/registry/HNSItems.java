package net.liukrast.hns.registry;

import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.item.KeyItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HNSItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(HNSConstants.MOD_ID);

    public static final DeferredItem<KeyItem> KEY = REGISTER.register("key", () -> new KeyItem(1, new Item.Properties()));

    private HNSItems() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
