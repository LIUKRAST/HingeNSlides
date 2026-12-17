package net.liukrast.hns.world.level.block;

import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.LargeDoorBlockEntity;
import net.liukrast.hns.world.level.block.shape.HRShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LargeDoorBlock extends DoorBlock {
    private static final HRShape SHAPE = new HRShape(box(0, 0, 0, 16, 16, 3));

    private final ResourceLocation texture;
    private final boolean manual;

    public LargeDoorBlock(SoundEvent openSound, SoundEvent closeSound, ResourceLocation texture, boolean manual, Properties properties) {
        super(openSound, closeSound, properties);
        this.texture = texture;
        this.manual = manual;
        registerDefaultState(defaultBlockState().setValue(getPartsProperty(), 3));
    }

    public ResourceLocation getTexture() {
        return texture;
    }

    public boolean isManual() {
        return manual;
    }

    @Override
    public void defineParts(Builder builder) {
        for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) builder.define(x, y, 0);
    }

    @Override
    protected VoxelShape getClosedShape(BlockState state) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getMovingShape(Direction facing, int x, int y, float opening) {
        return HRShape.leaves(facing, x, 3, 1.5 * Math.cos(opening * Math.PI / 2), 3 / 16.0);
    }

    @Override
    protected DoorBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new LargeDoorBlockEntity(pos, state);
    }
}
