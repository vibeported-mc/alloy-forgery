package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.client.ComponentUtils;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class AlloyForgeryEmiRecipe implements EmiRecipe {

    private static final Identifier FUEL_INDICATOR_TEXTURE = AlloyForgery.id("textures/gui/recipe_fuel_indicator.png");

    private static final int INPUT_SLOT_COLUMNS = 5;
    private static final int INPUT_SLOT_COUNT = 10;
    private static final int SLOT_TEXTURE_SIZE = 18;
    private static final int SLOT_TEXTURE_SHEET_WIDTH = 36;

    private final List<EmiIngredient> inputs;
    private final EmiStack output;

    private final int minForgeTier;
    private final int requiredFuel;

    private final Map<AlloyForgeRecipe.OverrideRange, ItemStack> overrides;

    private final Identifier recipeID;

    public AlloyForgeryEmiRecipe(RecipeHolder<AlloyForgeRecipe> recipeEntry) {
        var recipe = recipeEntry.value();

        //Convert inputs to a list of EMI Ingredients
        List<EmiIngredient> convertedInputs = new ArrayList<>();
        for (Map.Entry<Ingredient, Integer> entry : recipe.getIngredientsMap().entrySet()) {
            for (int i = entry.getValue(); i > 0; ) {
                int stackCount = Math.min(i, 64);

                convertedInputs.add(EmiIngredient.of(matchingStacks(entry.getKey(), stackCount)));

                i -= stackCount;
            }
        }

        this.inputs = convertedInputs;
        this.output = EmiStack.of(recipe.getBaseResult());

        this.minForgeTier = recipe.getMinForgeTier();
        this.requiredFuel = recipe.getFuelPerTick();

        this.overrides = recipe.getTierOverrides();

        // Adapted recipes keep the id of the recipe they were converted from so viewers
        // can tie them back to the original, but no json recipe exists under that id.
        // EMI expects such ids to be marked synthetic by prefixing the path with a slash.
        this.recipeID = recipe.secondaryID()
            .map(id -> Identifier.fromNamespaceAndPath(id.getNamespace(), "/" + id.getPath()))
            .orElseGet(() -> recipeEntry.id().identifier());
    }

    /**
     * As of 26.2 an {@link Ingredient} exposes its contents as item holders rather than
     * as ready made stacks, so the display stacks are built here
     */
    private static List<EmiStack> matchingStacks(Ingredient ingredient, int count) {
        return ingredient.items()
            .map(holder -> new ItemStack(holder, count))
            .map(EmiStack::of)
            .toList();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        //the min tier text
        var tierTextWidget = widgets.add(new CustomTextWidget(minTierText(minForgeTier), 8, 7, 0xFF404040, false));

        //the fuel required text
        widgets.addText(plainText(Component.translatable("tooltip.alloy-forgery.recipe.fuel_per_tick", requiredFuel)), 8, 20, 0xFF404040, false);

        //the fuel indicator, drawn backing first then the flame over it
        widgets.addTexture(FUEL_INDICATOR_TEXTURE, 107, 14, 10, 10, 0, 20, 10, 10, 16, 30);
        widgets.addTexture(FUEL_INDICATOR_TEXTURE, 111, 17, 16, 20, 0, 0, 16, 20, 16, 30);

        //the full input grid is always drawn, empty slots included
        var slotTexture = ComponentUtils.themedTextureID("input_slot_background.png");

        for (int i = 0; i < INPUT_SLOT_COUNT; i++) {
            int x = 7 + i % INPUT_SLOT_COLUMNS * SLOT_TEXTURE_SIZE;
            int y = 35 + i / INPUT_SLOT_COLUMNS * SLOT_TEXTURE_SIZE;

            widgets.addTexture(slotTexture, x, y, SLOT_TEXTURE_SIZE, SLOT_TEXTURE_SIZE, 0, 0,
                SLOT_TEXTURE_SIZE, SLOT_TEXTURE_SIZE, SLOT_TEXTURE_SHEET_WIDTH, SLOT_TEXTURE_SIZE);

            if (i < inputs.size()) widgets.addSlot(inputs.get(i), x, y).drawBack(false);
        }

        var outputWidget = widgets.add(new CustomSlotWidget(this.getOutputs().get(0), 104, 38, this));

        final MutableInt index = new MutableInt(0);
        final List<AlloyForgeRecipe.OverrideRange> overridesKeys = overrides.keySet().stream().toList();

        //add the tier cycling button
        widgets.add(new CustomButtonWidget(127, 2, () -> !overrides.isEmpty(), ((mouseX, mouseY, button) -> {
            if (index.incrementAndGet() > overrides.size()) index.setValue(0);

            Object tierArg;
            EmiStack currentStack;

            var currentIndex = index.getValue();

            if (currentIndex == 0) {
                tierArg = minForgeTier;
                currentStack = getOutputs().get(0);
            } else {
                AlloyForgeRecipe.OverrideRange range = overridesKeys.get(currentIndex - 1);

                tierArg = range;
                currentStack = EmiStack.of(overrides.get(range));
            }

            tierTextWidget.setText(minTierText(tierArg));
            outputWidget.setMutableStack(currentStack);
        })));
    }

    private static FormattedCharSequence minTierText(Object tierArg) {
        return plainText(Component.translatable("tooltip.alloy-forgery.recipe.min_tier", tierArg));
    }

    /**
     * Drops the styling the lang entries carry - they colour the {@code ": "} separator
     * gray, which is barely legible against EMI's light background
     */
    private static FormattedCharSequence plainText(Component component) {
        return Component.literal(component.getString()).getVisualOrderText();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return AlloyForgeryEmiPlugin.FORGE_CATEGORY;
    }

    @Override
    public @Nullable Identifier getId() {
        return recipeID;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Collections.singletonList(output);
    }

    @Override
    public int getDisplayWidth() {
        return 142;
    }

    @Override
    public int getDisplayHeight() {
        return 78;
    }
}
