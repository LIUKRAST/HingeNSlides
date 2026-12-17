package net.liukrast.hns.world.level.block.setting;

import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.hns.HNSConstants;

public final class HNSCategories {
    public static final SettingCategory BEHAVIOUR = new SettingCategory(HNSConstants.id("behaviour"));
    public static final SettingCategory SECURITY = new SettingCategory(HNSConstants.id("security"));
    public static final SettingCategory VISUAL = new SettingCategory(HNSConstants.id("visual"));

    private HNSCategories() {}
}
