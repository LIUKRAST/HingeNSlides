package net.liukrast.hns.world.level.block.setting;

import net.liukrast.blocknet.api.setting.BooleanSetting;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.hns.HNSConstants;

public class RedstoneSetting extends BooleanSetting {
    public static final SettingType<RedstoneSetting> TYPE = new SettingType<>(HNSConstants.id("redstone"));

    public RedstoneSetting(boolean defaultValue) {
        super(HNSCategories.BEHAVIOUR, defaultValue);
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }
}
