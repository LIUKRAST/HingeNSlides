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

public class OwnerSetting extends BlockNetSetting<UUID> {
    public static final SettingType<OwnerSetting> TYPE = new SettingType<>(HNSConstants.id("owner"));
    public static final UUID NONE = Util.NIL_UUID;

    public OwnerSetting() {
        super(HNSCategories.SECURITY, NONE);
    }

    public boolean isPresent() {
        return !get().equals(NONE);
    }

    public boolean isOwner(Player player) {
        return get().equals(player.getUUID()) || player.hasPermissions(2);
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
    public boolean canEdit(Player player) {
        return !isPresent() || isOwner(player);
    }

    @Override
    public @Nullable UUID sanitize(Player player, UUID value) {
        boolean allowed = isPresent() ? value.equals(NONE) : value.equals(player.getUUID());
        return allowed ? value : null;
    }
}
