package net.liukrast.hns.world.level.block.setting;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.liukrast.blocknet.api.setting.LabeledEnum;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.util.AMth;
import net.minecraft.network.chat.Component;

public enum DoorAnimation implements LabeledEnum {
    NORMAL("normal", AMth::sinIO, AMth::sinIO),
    VANILLA("vanilla", time -> 1, time -> 1),
    SLAM("slam", time -> AMth.polO(time, 3), time -> AMth.bouO(time, 0.35f, 3));

    private final String name;
    private final FloatUnaryOperator opening, closing;

    DoorAnimation(String name, FloatUnaryOperator opening, FloatUnaryOperator closing) {
        this.name = name;
        this.opening = opening;
        this.closing = closing;
    }

    public float ease(boolean open, float time) {
        return (open ? opening : closing).apply(time);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public Component getLabel() {
        return Component.translatable("gui." + HNSConstants.MOD_ID + ".animation." + name);
    }
}
