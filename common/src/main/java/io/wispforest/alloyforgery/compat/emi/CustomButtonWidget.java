package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.ButtonWidget;
import dev.emi.emi.api.widget.Widget;
import io.wispforest.alloyforgery.AlloyForgery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import java.util.List;
import java.util.function.BooleanSupplier;

public class CustomButtonWidget extends Widget {

    /**
     * The three button states stacked vertically - normal, hovered, disabled. These were
     * previously blitted out of the old forge_controller.png gui sheet at u=176, v=68,
     * which no longer exists now that the gui is themed and split into separate files.
     */
    private static final Identifier TEXTURE = AlloyForgery.id("textures/gui/recipe_cycle_button.png");
    private static final int SIZE = 12;
    private static final int TEXTURE_HEIGHT = SIZE * 3;

    private final int x, y;
    private final BooleanSupplier isActive;
    private final ButtonWidget.ClickAction action;
    private final List<ClientTooltipComponent> tooltipComponent =
        List.of(ClientTooltipComponent.create(Component.translatable("tooltip.alloy-forgery.recipe.button").getVisualOrderText()));

    public CustomButtonWidget(int x, int y, BooleanSupplier isActive, ButtonWidget.ClickAction action) {
        this.x = x;
        this.y = y;
        this.isActive = isActive;
        this.action = action;
    }

    @Override
    public Bounds getBounds() {
        return new Bounds(x, y, SIZE, SIZE);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        int v = 0;
        if (!this.isActive.getAsBoolean()) {
            v += SIZE * 2;
        } else if (getBounds().contains(mouseX, mouseY)) {
            v += SIZE;
        }

        // gui drawing is pipeline driven as of 26.2 - the texture travels with the blit
        // rather than being bound up front through RenderSystem
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.x, this.y, 0, v, SIZE, SIZE, SIZE, TEXTURE_HEIGHT);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!isActive.getAsBoolean()) return false;
        action.click(mouseX, mouseY, button);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        return true;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        return tooltipComponent;
    }
}
