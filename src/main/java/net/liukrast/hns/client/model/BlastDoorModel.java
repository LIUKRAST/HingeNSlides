package net.liukrast.hns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.entity.BlastDoorBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public class BlastDoorModel implements DoorModel<BlastDoorBlockEntity> {
    private static final ResourceLocation BASE = HNSConstants.id("textures/entity/blast_door/base.png");
    private static final ResourceLocation OVERLAY = HNSConstants.id("textures/entity/blast_door/overlay.png");

    private final ModelPart right, left;

    public BlastDoorModel() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 0).addBox(0, -48, -7, 48, 48, 7), PartPose.offset(-8, 24, -1));
        mesh.getRoot().addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 55).addBox(0, -48, -7, 48, 48, 7), PartPose.offset(40, 24, -1));
        ModelPart root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        right = root.getChild("right");
        left = root.getChild("left");
    }

    @Override
    public void setupAnim(BlastDoorBlockEntity door, float opening) {
        right.x = -8 - opening * 48;
        left.x = 40 + opening * 48;
    }

    @Override
    public void render(BlastDoorBlockEntity door, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        renderLayer(poseStack, buffers, BASE, light, overlay, 0xFF000000 | door.getColor());
        renderLayer(poseStack, buffers, OVERLAY, light, overlay, 0xFFFFFFFF);
    }

    private void renderLayer(PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int light, int overlay, int color) {
        var buffer = buffers.getBuffer(RenderType.entityCutout(texture));
        right.render(poseStack, buffer, light, overlay, color);
        left.render(poseStack, buffer, light, overlay, color);
    }

    @Override
    public AABB getBounds(AABB controller, Direction facing) {
        Direction right = facing.getCounterClockWise();
        return DoorModel.expand(DoorModel.expand(controller, right, 8), right, -3).expandTowards(0, 2, 0);
    }
}
