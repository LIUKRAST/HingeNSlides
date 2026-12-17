package net.liukrast.hns;

import net.liukrast.hns.datagen.HNSDatagen;
import net.liukrast.hns.registry.HNSBlockEntityTypes;
import net.liukrast.hns.registry.HNSBlocks;
import net.liukrast.hns.registry.HNSCreativeModeTabs;
import net.liukrast.hns.registry.HNSDataComponentTypes;
import net.liukrast.hns.registry.HNSItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HNSConstants.MOD_ID)
public class HingeNSlides {
    public HingeNSlides(IEventBus bus) {
        HNSDataComponentTypes.init(bus);
        HNSBlocks.init(bus);
        HNSBlockEntityTypes.init(bus);
        HNSItems.init(bus);
        HNSCreativeModeTabs.init(bus);
        bus.addListener(HNSDatagen::gatherData);
    }
}
