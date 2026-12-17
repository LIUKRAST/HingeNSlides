package net.liukrast.hns.world.level.block.entity;

import net.liukrast.blocknet.api.setting.FloatSetting;
import net.liukrast.hns.registry.HNSBlockEntityTypes;
import net.liukrast.hns.world.level.block.LargeDoorBlock;
import net.liukrast.hns.world.level.block.setting.HNSCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class LargeDoorBlockEntity extends DoorBlockEntity {
    private final FloatSetting hinge = addSynced("hinge", new FloatSetting(HNSCategories.VISUAL, 90, 0, 180, 1));

    public LargeDoorBlockEntity(BlockPos pos, BlockState state) {
        super(HNSBlockEntityTypes.LARGE_DOOR.get(), pos, state, ((LargeDoorBlock) state.getBlock()).isManual(), 1);
    }

    public float getHinge() {
        return hinge.get();
    }

    public ResourceLocation getTexture() {
        return ((LargeDoorBlock) getBlockState().getBlock()).getTexture();
    }
}
