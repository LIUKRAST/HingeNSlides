package net.liukrast.hns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.hns.world.level.block.entity.LargeDoorBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class LargeDoorModel implements DoorModel<LargeDoorBlockEntity> {
    private final ModelPart right, left;

    public LargeDoorModel() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -48, 0, 24, 48, 3)
                .texOffs(3, 51).addBox(18, -26, -1, 5, 8, 1), PartPose.offset(-8, 24, -8));
        mesh.getRoot().addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-24, -48, 0, 24, 48, 3).mirror(false)
                .texOffs(3, 51).addBox(-23, -26, -1, 5, 8, 1), PartPose.offset(40, 24, -8));
        ModelPart root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        right = root.getChild("right");
        left = root.getChild("left");
    }

    @Override
    public void setupAnim(LargeDoorBlockEntity door, float opening) {
        right.yRot = opening * door.getHinge() * Mth.DEG_TO_RAD;
        left.yRot = -right.yRot;
    }

    @Override
    public void render(LargeDoorBlockEntity door, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        var buffer = buffers.getBuffer(RenderType.entityCutout(door.getTexture()));
        right.render(poseStack, buffer, light, overlay);
        left.render(poseStack, buffer, light, overlay);
    }

    @Override
    public AABB getBounds(AABB controller, Direction facing) {
        return DoorModel.expand(controller, facing.getCounterClockWise(), 2).expandTowards(0, 2, 0).inflate(1.5, 0, 1.5);
    }
}
