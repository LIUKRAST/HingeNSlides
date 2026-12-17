package net.liukrast.hns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.util.AMth;
import net.liukrast.hns.world.level.block.GarageDoorBlock;
import net.liukrast.hns.world.level.block.entity.GarageDoorBlockEntity;
import net.liukrast.hns.world.level.block.setting.GarageDoorTexture;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.Set;

public class GarageDoorModel implements DoorModel<GarageDoorBlockEntity> {
    private static final ResourceLocation BASE_NORMAL = HNSConstants.id("textures/entity/garage_door/base_normal.png");
    private static final ResourceLocation GLASS_NORMAL = HNSConstants.id("textures/entity/garage_door/glass_normal.png");
    private static final ResourceLocation BASE_CONNECTED = HNSConstants.id("textures/entity/garage_door/base_connected.png");
    private static final ResourceLocation GLASS_CONNECTED = HNSConstants.id("textures/entity/garage_door/glass_connected.png");
    private static final float THIRD = 1 / 3f;
    private static final int LEFT = 1, RIGHT = 2;

    private final Column[] columns = new Column[4];

    private record Column(ModelPart top, ModelPart middle, ModelPart bottom) {
        static Column create(int index) {
            Set<Direction> faces = EnumSet.allOf(Direction.class);
            if ((index & LEFT) != 0) faces.remove(Direction.WEST);
            if ((index & RIGHT) != 0) faces.remove(Direction.EAST);
            MeshDefinition mesh = new MeshDefinition();
            for (int row = 0; row < 3; row++) {
                mesh.getRoot().addOrReplaceChild("panel_" + row, CubeListBuilder.create().texOffs(index * 40, row * 20).addBox(0, 0, 0, 16, 16, 4, faces),
                        PartPose.offset(-8, -24 + row * 16, -8));
            }
            ModelPart root = LayerDefinition.create(mesh, 256, 64).bakeRoot();
            return new Column(root.getChild("panel_0"), root.getChild("panel_1"), root.getChild("panel_2"));
        }
    }

    public GarageDoorModel() {
        for (int i = 0; i < columns.length; i++) columns[i] = Column.create(i);
    }

    private Column getColumn(GarageDoorBlockEntity door) {
        BlockState state = door.getBlockState();
        return columns[(state.getValue(GarageDoorBlock.LEFT) ? LEFT : 0) + (state.getValue(GarageDoorBlock.RIGHT) ? RIGHT : 0)];
    }

    @Override
    public void setupAnim(GarageDoorBlockEntity door, float opening) {
        Column column = getColumn(door);
        float first = AMth.sec(opening, 0, THIRD), second = AMth.sec(opening, THIRD, THIRD * 2), third = AMth.sec(opening, THIRD * 2, 1);

        column.top.xRot = -first * Mth.HALF_PI;
        column.top.z = -8 + (first + second + third) * 16;

        column.middle.y = -8 - first * 16;
        column.middle.xRot = -second * Mth.HALF_PI;
        column.middle.z = -8 + (second + third) * 16;

        column.bottom.y = 8 - (first + second) * 16;
        column.bottom.xRot = -third * Mth.HALF_PI;
        column.bottom.z = -8 + third * 16;
    }

    @Override
    public void render(GarageDoorBlockEntity door, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        boolean connected = door.getTexture() == GarageDoorTexture.CONNECTED;
        Column column = getColumn(door);
        renderLayer(column, poseStack, buffers, connected ? BASE_CONNECTED : BASE_NORMAL, light, overlay, 0xFF000000 | door.getColor());
        renderLayer(column, poseStack, buffers, connected ? GLASS_CONNECTED : GLASS_NORMAL, light, overlay, 0xFFFFFFFF);
    }

    private static void renderLayer(Column column, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int light, int overlay, int color) {
        var buffer = buffers.getBuffer(RenderType.entityCutout(texture));
        column.top.render(poseStack, buffer, light, overlay, color);
        column.middle.render(poseStack, buffer, light, overlay, color);
        column.bottom.render(poseStack, buffer, light, overlay, color);
    }

    @Override
    public AABB getBounds(AABB controller, Direction facing) {
        return DoorModel.expand(controller, facing, -2).expandTowards(0, GarageDoorBlock.HEIGHT - 1, 0);
    }
}
