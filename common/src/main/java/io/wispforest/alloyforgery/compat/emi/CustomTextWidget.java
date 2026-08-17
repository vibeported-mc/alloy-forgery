package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

public class CustomTextWidget extends Widget {

    private static final Minecraft CLIENT = Minecraft.getInstance();

    private FormattedCharSequence text;
    private final int x, y;
    private final int color;
    private final boolean shadow;

    public CustomTextWidget(FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.shadow = shadow;
    }

    public void setText(FormattedCharSequence text) {
        this.text = text;
    }

    @Override
    public Bounds getBounds() {
        return new Bounds(this.x, this.y, CLIENT.font.width(this.text), CLIENT.font.lineHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.text(CLIENT.font, this.text, this.x, this.y, this.color, this.shadow);
    }
}
