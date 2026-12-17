package net.liukrast.hns.client.gui;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.LabeledRow;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.liukrast.blocknet.api.client.widget.HoldButton;
import net.liukrast.blocknet.api.client.widget.PlayerLabel;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.setting.OwnerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class OwnerRow extends LabeledRow<UUID> {
    private @Nullable UUID shown;
    private boolean editable;
    private @Nullable AbstractWidget header, release;

    public OwnerRow(SettingContext<UUID> context) {
        super(context);
        refresh();
    }

    @Override
    public void refresh() {
        if (context.value().equals(shown) && context.editable() == editable) return;
        shown = context.value();
        editable = context.editable();
        List.copyOf(children()).forEach(this::remove);
        release = null;
        if (shown.equals(OwnerSetting.NONE)) {
            header = add(new BlockNetButton(text("claim"), () -> context.setValue(Minecraft.getInstance().player.getUUID())));
        } else {
            header = add(new PlayerLabel(shown));
            if (editable) release = add(new HoldButton(text("release"), () -> context.setValue(OwnerSetting.NONE)));
        }
        requestLayout();
    }

    private static Component text(String key) {
        return Component.translatable("gui." + HNSConstants.MOD_ID + ".owner." + key);
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        if (header != null) header.setRectangle(controlWidth, 16, x, y + 2);
        if (release == null) return 0;
        release.setRectangle(getWidth() - PADDING * 2, 16, getX() + PADDING, y + LINE_HEIGHT);
        return 16 + PADDING;
    }
}
