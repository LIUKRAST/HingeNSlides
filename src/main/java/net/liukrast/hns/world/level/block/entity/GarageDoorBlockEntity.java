package net.liukrast.hns.world.level.block.entity;

import net.liukrast.blocknet.api.setting.ColorSetting;
import net.liukrast.blocknet.api.setting.EnumSetting;
import net.liukrast.hns.registry.HNSBlockEntityTypes;
import net.liukrast.hns.world.level.block.GarageDoorBlock;
import net.liukrast.hns.world.level.block.setting.GarageDoorTexture;
import net.liukrast.hns.world.level.block.setting.HNSCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class GarageDoorBlockEntity extends DoorBlockEntity {
    private final EnumSetting<GarageDoorTexture> texture = addSynced("texture", new EnumSetting<>(HNSCategories.VISUAL, GarageDoorTexture.NORMAL));
    private final ColorSetting color = addSynced("color", new ColorSetting(HNSCategories.VISUAL, 0xFFFFFF));

    public GarageDoorBlockEntity(BlockPos pos, BlockState state) {
        super(HNSBlockEntityTypes.GARAGE_DOOR.get(), pos, state, false, 1);
    }

    public GarageDoorTexture getTexture() {
        return texture.get();
    }

    public int getColor() {
        return color.get();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        BlockState state = getBlockState();
        if (level != null && !level.isClientSide && (state.getValue(GarageDoorBlock.LEFT) || state.getValue(GarageDoorBlock.RIGHT))) {
            level.scheduleTick(worldPosition, state.getBlock(), 1);
        }
    }
}
