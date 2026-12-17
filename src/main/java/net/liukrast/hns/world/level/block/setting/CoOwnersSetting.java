package net.liukrast.hns.world.level.block.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.hns.HNSConstants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class CoOwnersSetting extends BlockNetSetting<List<UUID>> {
    public static final SettingType<CoOwnersSetting> TYPE = new SettingType<>(HNSConstants.id("co_owners"));
    public static final int MAX = 16;

    private final OwnerSetting owner;

    public CoOwnersSetting(OwnerSetting owner) {
        super(HNSCategories.SECURITY, List.of());
        this.owner = owner;
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<List<UUID>> codec() {
        return UUIDUtil.CODEC.listOf();
    }

    @Override
    public boolean canView(Player player) {
        return owner.isPresent();
    }

    @Override
    public boolean canEdit(Player player) {
        return owner.isOwner(player);
    }

    @Override
    public @Nullable List<UUID> sanitize(Player player, List<UUID> value) {
        List<UUID> players = value.stream().distinct().filter(id -> !id.equals(OwnerSetting.NONE) && !id.equals(owner.get())).toList();
        return players.size() > MAX ? null : players;
    }
}
