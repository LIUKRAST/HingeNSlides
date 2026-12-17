package net.liukrast.hns.world.level.block.setting;

import net.liukrast.blocknet.api.setting.LabeledEnum;
import net.liukrast.hns.HNSConstants;
import net.minecraft.network.chat.Component;

public enum GarageDoorTexture implements LabeledEnum {
    NORMAL("normal"),
    CONNECTED("connected");

    private final String name;

    GarageDoorTexture(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public Component getLabel() {
        return Component.translatable("gui." + HNSConstants.MOD_ID + ".texture." + name);
    }
}
