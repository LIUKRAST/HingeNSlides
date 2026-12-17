package net.liukrast.hns.world.level.block;

import net.liukrast.hns.world.level.block.entity.BlastDoorBlockEntity;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.liukrast.hns.world.level.block.shape.HRShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlastDoorBlock extends DoorBlock {
    private static final HRShape SHAPE = new HRShape(box(0, 0, 0, 16, 16, 7));

    public BlastDoorBlock(Properties properties) {
        super(SoundEvents.BEACON_ACTIVATE, SoundEvents.BEACON_DEACTIVATE, properties);
        registerDefaultState(defaultBlockState().setValue(getPartsProperty(), 6));
    }

    @Override
    public void defineParts(Builder builder) {
        for (int x = 0; x < 6; x++) for (int y = 0; y < 3; y++) builder.define(x, y, 0);
    }

    @Override
    protected VoxelShape getClosedShape(BlockState state) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getMovingShape(Direction facing, int x, int y, float opening) {
        return HRShape.leaves(facing, x, 6, 3 * (1 - opening), 7 / 16.0);
    }

    @Override
    protected DoorBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BlastDoorBlockEntity(pos, state);
    }
}
