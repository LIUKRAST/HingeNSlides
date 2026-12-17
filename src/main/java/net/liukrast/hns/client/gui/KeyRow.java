package net.liukrast.hns.client.gui;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.LabeledRow;
import net.liukrast.blocknet.api.client.widget.HoldButton;
import net.liukrast.hns.HNSConstants;
import net.liukrast.hns.world.level.block.setting.KeySetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public class KeyRow extends LabeledRow<UUID> {
    private static final Component NO_KEY = Component.translatable("gui." + HNSConstants.MOD_ID + ".key.none");
    private static final int TEXT_COLOR = 0xFFA0A0A0;

    private final HoldButton unbind;

    public KeyRow(SettingContext<UUID> context) {
        super(context);
        unbind = add(new HoldButton(Component.translatable("gui." + HNSConstants.MOD_ID + ".key.unbind"), () -> context.setValue(KeySetting.NONE)));
        refresh();
    }

    @Override
    public void refresh() {
        unbind.visible = !context.value().equals(KeySetting.NONE);
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        unbind.setRectangle(controlWidth, 16, x, y + 2);
        return 0;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        if (unbind.visible) return;
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, NO_KEY, getRight() - PADDING - font.width(NO_KEY), getY() + (LINE_HEIGHT - 8) / 2, TEXT_COLOR);
    }
}
