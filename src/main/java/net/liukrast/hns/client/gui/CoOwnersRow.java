package net.liukrast.hns.client.gui;

import com.mojang.authlib.GameProfile;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.LabeledRow;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.liukrast.blocknet.api.client.widget.PlayerLabel;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.setting.CoOwnersSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CoOwnersRow extends LabeledRow<List<UUID>> {
    private static final int ENTRY_HEIGHT = 18;
    private static final int BUTTON_WIDTH = 50;

    private final BlockNetButton toggle;
    private final List<Entry> entries = new ArrayList<>();
    private boolean adding;

    private record Entry(PlayerLabel player, BlockNetButton button) {}

    public CoOwnersRow(SettingContext<List<UUID>> context) {
        super(context);
        toggle = add(new BlockNetButton(text("add"), () -> setAdding(!adding)));
        refresh();
    }

    private static Component text(String key) {
        return Component.translatable("gui." + HNSConstants.MOD_ID + ".co_owners." + key);
    }

    private void setAdding(boolean adding) {
        this.adding = adding;
        refresh();
    }

    @Override
    public void refresh() {
        for (Entry entry : entries) {
            remove(entry.player);
            remove(entry.button);
        }
        entries.clear();

        List<UUID> candidates = candidates();
        toggle.visible = context.editable() && context.value().size() < CoOwnersSetting.MAX;
        toggle.setMessage(!adding ? text("add") : candidates.isEmpty() ? text("nobody") : text("cancel"));
        if (adding) {
            for (UUID id : candidates) addEntry(id, "add", () -> {
                List<UUID> players = new ArrayList<>(context.value());
                players.add(id);
                adding = false;
                context.setValue(players);
            });
        } else {
            for (UUID id : context.value()) addEntry(id, "remove", () ->
                    context.setValue(context.value().stream().filter(other -> !other.equals(id)).toList()));
        }
        requestLayout();
    }

    private void addEntry(UUID id, String action, Runnable onPress) {
        Entry entry = new Entry(add(new PlayerLabel(id)), add(new BlockNetButton(text(action), onPress)));
        entry.button.visible = context.editable();
        entries.add(entry);
    }

    private List<UUID> candidates() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return List.of();
        return connection.getOnlinePlayers().stream().map(info -> info.getProfile()).map(GameProfile::getId)
                .filter(id -> !id.equals(context.valueOf("owner")) && !context.value().contains(id)).toList();
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        toggle.setRectangle(controlWidth, 16, x, y + 2);
        for (int i = 0; i < entries.size(); i++) {
            int top = y + LINE_HEIGHT + i * ENTRY_HEIGHT;
            entries.get(i).player.setRectangle(getWidth() - BUTTON_WIDTH - PADDING * 3, 16, getX() + PADDING, top);
            entries.get(i).button.setRectangle(BUTTON_WIDTH, 16, getRight() - PADDING - BUTTON_WIDTH, top);
        }
        return entries.isEmpty() ? 0 : entries.size() * ENTRY_HEIGHT + PADDING;
    }
}
