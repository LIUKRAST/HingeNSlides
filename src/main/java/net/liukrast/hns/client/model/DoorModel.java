package net.liukrast.hns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public interface DoorModel<T extends DoorBlockEntity> {
    void setupAnim(T door, float opening);

    void render(T door, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay);

    AABB getBounds(AABB controller, Direction facing);

    static AABB expand(AABB box, Direction direction, double blocks) {
        return box.expandTowards(direction.getStepX() * blocks, direction.getStepY() * blocks, direction.getStepZ() * blocks);
    }
}
