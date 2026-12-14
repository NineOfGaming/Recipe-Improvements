package dev.nineofgaming.recipe_fallback.mixins;

import dev.nineofgaming.recipe_fallback.config.RecipeFallbackConfig;
import dev.nineofgaming.recipe_fallback.ui.RecipeBookCloseHandler;
import dev.nineofgaming.recipe_fallback.ui.RecipeBookScrollHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin extends Screen {
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    //? if >=26.4 {
    // Scrolling is inherited in 26.4; let the recipe book handle it before the screen's children.
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
        return this.recipe_fallback$scrollRecipeBookPages(mouseX, mouseY, verticalScroll)
                || super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
    }
    //?} else {
    /*
    @Inject(method = "mouseScrolled(DDDD)Z", at = @At("HEAD"), cancellable = true)
    private void recipe_fallback$onMouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalScroll,
            double verticalScroll,
            CallbackInfoReturnable<Boolean> callbackInfo
    ) {
        if (this.recipe_fallback$scrollRecipeBookPages(mouseX, mouseY, verticalScroll)) {
            callbackInfo.setReturnValue(true);
        }
    }
    *///?}

    @Unique
    private boolean recipe_fallback$scrollRecipeBookPages(double mouseX, double mouseY, double verticalScroll) {
        if (!RecipeFallbackConfig.shouldEnableRecipeBookMouseWheelScroll() || verticalScroll == 0.0D) {
            return false;
        }

        if (!((Object) this instanceof AbstractRecipeBookScreen recipeBookScreen)) {
            return false;
        }

        RecipeBookComponent<?> recipeBookComponent =
                ((AbstractRecipeBookScreenAccessor) recipeBookScreen).recipe_fallback$getRecipeBookComponent();
        if (recipeBookComponent == null) {
            return false;
        }

        return ((RecipeBookScrollHandler) recipeBookComponent).recipe_fallback$mouseScrolled(mouseX, mouseY, verticalScroll);
    }

    @Inject(method = "onClose", at = @At("HEAD"))
    private void recipe_fallback$closeRecipeBookWhenScreenCloses(CallbackInfo callbackInfo) {
        if (!RecipeFallbackConfig.shouldCloseRecipeBookOnScreenClose()) {
            return;
        }

        if (!((Object) this instanceof AbstractRecipeBookScreen recipeBookScreen)) {
            return;
        }

        RecipeBookComponent<?> recipeBookComponent =
                ((AbstractRecipeBookScreenAccessor) recipeBookScreen).recipe_fallback$getRecipeBookComponent();
        if (recipeBookComponent == null) {
            return;
        }

        ((RecipeBookCloseHandler) recipeBookComponent).recipe_fallback$closeForScreenClose();
    }
}
