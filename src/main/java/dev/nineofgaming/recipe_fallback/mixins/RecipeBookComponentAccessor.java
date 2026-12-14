package dev.nineofgaming.recipe_fallback.mixins;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
//? if >=26.4 {
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    //? if >=26.4 {
    @Accessor("overlay")
    OverlayRecipeComponent recipe_fallback$getOverlay();
    //?} else {
    /*
    @Invoker("getXOrigin")
    int recipe_fallback$getXOrigin();

    @Invoker("getYOrigin")
    int recipe_fallback$getYOrigin();
    *///?}
}
