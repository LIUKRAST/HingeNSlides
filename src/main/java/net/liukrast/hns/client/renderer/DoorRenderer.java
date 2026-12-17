package net.liukrast.hns.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.hns.client.model.DoorModel;
import net.liukrast.hns.world.level.block.DoorBlock;
import net.liukrast.hns.world.level.block.entity.DoorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public class DoorRenderer<T extends DoorBlockEntity> implements BlockEntityRenderer<T> {
    private final DoorModel<T> model;

    public DoorRenderer(DoorModel<T> model) {
        this.model = model;
    }

    @Override
    public void render(T door, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = door.getBlockState().getValue(DoorBlock.FACING);
        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        poseStack.scale(-1, -1, 1);
        model.setupAnim(door, door.getOpening(partialTick));
        model.render(door, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(T door) {
        return model.getBounds(new AABB(door.getBlockPos()), door.getBlockState().getValue(DoorBlock.FACING));
    }
}
