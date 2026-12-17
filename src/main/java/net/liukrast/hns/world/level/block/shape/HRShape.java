package net.liukrast.hns.world.level.block.shape;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class HRShape {
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public HRShape(VoxelShape northShape) {
        VoxelShape shape = northShape;
        for (Direction direction = Direction.NORTH; !shapes.containsKey(direction); direction = direction.getClockWise()) {
            shapes.put(direction, shape);
            shape = rotate(shape);
        }
    }

    public VoxelShape get(Direction direction) {
        return shapes.get(direction);
    }

    public static VoxelShape slab(Direction facing, double from, double to, double bottom, double depth) {
        double start = Math.clamp(from, 0, 1), end = Math.clamp(to, 0, 1), low = Math.clamp(bottom, 0, 1);
        if (end - start < 1e-4 || 1 - low < 1e-4) return Shapes.empty();
        return switch (facing) {
            case EAST -> Shapes.box(1 - depth, low, 1 - end, 1, 1, 1 - start);
            case SOUTH -> Shapes.box(start, low, 1 - depth, end, 1, 1);
            case WEST -> Shapes.box(0, low, start, depth, 1, end);
            default -> Shapes.box(1 - end, low, 0, 1 - start, 1, depth);
        };
    }

    public static VoxelShape leaves(Direction facing, int x, double width, double leaf, double depth) {
        return Shapes.or(slab(facing, -x, leaf - x, 0, depth), slab(facing, width - leaf - x, width - x, 0, depth));
    }

    private static VoxelShape rotate(VoxelShape shape) {
        VoxelShape[] result = {Shapes.empty()};
        shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> result[0] = Shapes.or(result[0], Shapes.box(1 - z2, y1, x1, 1 - z1, y2, x2)));
        return result[0];
    }
}
