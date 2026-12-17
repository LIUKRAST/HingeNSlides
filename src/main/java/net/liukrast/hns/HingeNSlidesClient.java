package net.liukrast.hns;

import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.liukrast.hns.client.gui.CoOwnersRow;
import net.liukrast.hns.client.gui.KeyRow;
import net.liukrast.hns.client.gui.OwnerRow;
import net.liukrast.hns.client.gui.RedstoneRow;
import net.liukrast.hns.client.model.BlastDoorModel;
import net.liukrast.hns.client.model.GarageDoorModel;
import net.liukrast.hns.client.model.LargeDoorModel;
import net.liukrast.hns.client.renderer.DoorRenderer;
import net.liukrast.hns.registry.HNSBlockEntityTypes;
import net.liukrast.hns.world.level.block.setting.CoOwnersSetting;
import net.liukrast.hns.world.level.block.setting.HNSCategories;
import net.liukrast.hns.world.level.block.setting.KeySetting;
import net.liukrast.hns.world.level.block.setting.OwnerSetting;
import net.liukrast.hns.world.level.block.setting.RedstoneSetting;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = HNSConstants.MOD_ID, dist = Dist.CLIENT)
public class HingeNSlidesClient {
    public HingeNSlidesClient(IEventBus bus) {
        bus.addListener(HingeNSlidesClient::registerRenderers);
        bus.addListener(HingeNSlidesClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HNSBlockEntityTypes.GARAGE_DOOR.get(), context -> new DoorRenderer<>(new GarageDoorModel()));
        event.registerBlockEntityRenderer(HNSBlockEntityTypes.BLAST_DOOR.get(), context -> new DoorRenderer<>(new BlastDoorModel()));
        event.registerBlockEntityRenderer(HNSBlockEntityTypes.LARGE_DOOR.get(), context -> new DoorRenderer<>(new LargeDoorModel()));
    }

    private static void registerVisuals(RegisterBlockNetVisualsEvent event) {
        event.registerIcon(HNSCategories.BEHAVIOUR, BlockNetIcons.WRENCH);
        event.registerIcon(HNSCategories.SECURITY, BlockNetIcons.LOCK);
        event.registerIcon(HNSCategories.VISUAL, BlockNetIcons.EYE);
        event.registerRow(RedstoneSetting.TYPE, (setting, context) -> new RedstoneRow(context));
        event.registerRow(KeySetting.TYPE, (setting, context) -> new KeyRow(context));
        event.registerRow(OwnerSetting.TYPE, (setting, context) -> new OwnerRow(context));
        event.registerRow(CoOwnersSetting.TYPE, (setting, context) -> new CoOwnersRow(context));
    }
}
