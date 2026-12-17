package net.liukrast.hns.registry;

import net.liukrast.blocknet.registry.BlockNetItems;
import net.liukrast.hns.HNSConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HNSCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HNSConstants.MOD_ID);

    static {
        REGISTER.register("main_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + HNSConstants.MOD_ID))
                .icon(HNSBlocks.LARGE_SPRUCE_DOOR::toStack)
                .displayItems((parameters, output) -> {
                    output.accept(HNSBlocks.LARGE_SPRUCE_DOOR);
                    output.accept(HNSBlocks.LARGE_IRON_DOOR);
                    output.accept(HNSBlocks.GARAGE_DOOR);
                    output.accept(HNSBlocks.BLAST_DOOR);
                    output.accept(HNSItems.KEY);
                    output.accept(BlockNetItems.WRENCH);
                })
                .build());
    }

    private HNSCreativeModeTabs() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
