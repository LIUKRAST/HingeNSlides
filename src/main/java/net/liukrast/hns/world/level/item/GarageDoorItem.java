package net.liukrast.hns.world.level.item;

import net.liukrast.hns.world.level.block.GarageDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GarageDoorItem extends BlockItem {
    private final GarageDoorBlock door;

    public GarageDoorItem(GarageDoorBlock door, Properties properties) {
        super(door, properties);
        this.door = door;
    }

    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (context.replacingClickedOnBlock() || context.isSecondaryUseActive() || face.getAxis().isVertical()) return context;
        BlockPos clicked = context.getClickedPos().relative(face.getOpposite());
        BlockState state = context.getLevel().getBlockState(clicked);
        if (!state.is(door) || state.getValue(GarageDoorBlock.FACING).getAxis() == face.getAxis()) return context;
        return BlockPlaceContext.at(context, door.getControllerPos(clicked, state).relative(face), face);
    }
}
