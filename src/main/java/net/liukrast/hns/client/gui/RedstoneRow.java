package net.liukrast.hns.client.gui;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.SwitchRow;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.setting.KeySetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class RedstoneRow extends SwitchRow {
    private static final Component WARNING = Component.translatable("gui." + HNSConstants.MOD_ID + ".redstone.warning");
    private static final int WARNING_COLOR = 0xFFFFC83D;
    private static final int TEXT_HEIGHT = 10;

    private List<FormattedCharSequence> warning = List.of();

    public RedstoneRow(SettingContext<Boolean> context) {
        super(context);
    }

    @Override
    public void refresh() {
        super.refresh();
        requestLayout();
    }

    private boolean isUnsafe() {
        Object key = context.valueOf("key");
        return context.value() && key != null && !key.equals(KeySetting.NONE);
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        super.layoutControl(x, y, controlWidth);
        warning = isUnsafe() ? Minecraft.getInstance().font.split(WARNING, getWidth() - PADDING * 2) : List.of();
        return warning.isEmpty() ? 0 : warning.size() * TEXT_HEIGHT + PADDING;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < warning.size(); i++) {
            graphics.drawString(Minecraft.getInstance().font, warning.get(i), getX() + PADDING, getY() + LINE_HEIGHT + i * TEXT_HEIGHT, WARNING_COLOR);
        }
    }
}
