package net.liukrast.hns.world.level.block.entity;

import net.liukrast.blocknet.api.setting.ColorSetting;
import net.liukrast.hns.registry.HNSBlockEntityTypes;
import net.liukrast.hns.world.level.block.setting.HNSCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlastDoorBlockEntity extends DoorBlockEntity {
    private final ColorSetting color = addSynced("color", new ColorSetting(HNSCategories.VISUAL, 0x2A3047));

    public BlastDoorBlockEntity(BlockPos pos, BlockState state) {
        super(HNSBlockEntityTypes.BLAST_DOOR.get(), pos, state, false, 5);
    }

    public int getColor() {
        return color.get();
    }
}
