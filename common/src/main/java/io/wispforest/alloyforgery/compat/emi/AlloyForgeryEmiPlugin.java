package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import io.wispforest.alloyforgery.AlloyForgeScreenHandler;
import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.forges.ForgeRegistry;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public class AlloyForgeryEmiPlugin implements EmiPlugin {

    private static final Identifier FORGE_ID = AlloyForgery.id("alloy_forge");
    public static final EmiRecipeCategory FORGE_CATEGORY = new EmiRecipeCategory(FORGE_ID, EmiStack.of(ForgeRegistry.getControllerBlocks().get(0)));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(FORGE_CATEGORY);

        for (Block controller : ForgeRegistry.getControllerBlocks()) {
            registry.addWorkstation(FORGE_CATEGORY, EmiStack.of(controller));
        }

        var recipes = registry.getRecipeManager().byType(AlloyForgeRecipe.Type.INSTANCE);

        for (var recipeEntry : recipes) {
            registry.addRecipe(new AlloyForgeryEmiRecipe(recipeEntry));
        }

        registry.addRecipeHandler(AlloyForgeScreenHandler.ALLOY_FORGE_SCREEN_HANDLER_TYPE, new AlloyForgeryEmiRecipeHandler());
    }
}
