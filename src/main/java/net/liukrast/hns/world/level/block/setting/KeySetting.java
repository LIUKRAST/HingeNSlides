package net.liukrast.hns.world.level.block.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.hns.HNSConstants;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class KeySetting extends BlockNetSetting<UUID> {
    public static final SettingType<KeySetting> TYPE = new SettingType<>(HNSConstants.id("key"));
    public static final UUID NONE = Util.NIL_UUID;
    public static final UUID HIDDEN = new UUID(0, 1);

    public KeySetting() {
        super(HNSCategories.SECURITY, NONE);
    }

    public boolean isPresent() {
        return !get().equals(NONE);
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<UUID> codec() {
        return UUIDUtil.CODEC;
    }

    @Override
    public UUID valueFor(Player player) {
        return isPresent() ? HIDDEN : NONE;
    }

    @Override
    public @Nullable UUID sanitize(Player player, UUID value) {
        return value.equals(NONE) ? NONE : null;
    }
}
