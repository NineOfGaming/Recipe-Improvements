package dev.nineofgaming.recipe_fallback.mixins;

import dev.nineofgaming.recipe_fallback.config.RecipeFallbackConfig;
import dev.nineofgaming.recipe_fallback.ui.ModifiedRecipeBookCategory;
import dev.nineofgaming.recipe_fallback.ui.RecipeBookTabTooltipHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
//? if >=26.4 {
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
//?} else {
/*import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
*///?}
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

//? if >=26.4 {
@Mixin(ItemTabButton.class)
//?} else {
/*@Mixin(RecipeBookTabButton.class)
*///?}
abstract class RecipeBookTabButtonMixin {
    @Unique
    private static final boolean recipe_fallback$rbipLoaded = FabricLoader.getInstance().isModLoaded("rbip");

    @Unique
    private static final Method recipe_fallback$rbipCreativeTabGetter =
            recipe_fallback$findRbipCreativeTabGetter();

    @Shadow
    private float animationTime;

    //? if <26.4 {
    /*@Shadow
    public abstract ExtendedRecipeBookCategory getCategory();
    *///?}

    //? if >=26.4 {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "extractContents", at = @At("HEAD"))
    *///?}
    private void recipe_fallback$disableRecipeBookTabAnimation(
            GuiGraphicsExtractor guiGraphics,
            //? if <26.4 {
            /*
            int mouseX,
            int mouseY,
            float partialTick,
            *///?}
            CallbackInfo callbackInfo
    ) {
        //? if >=26.4 {
        if (!(((ItemTabButton) (Object) this).tab() instanceof RecipeBookComponent.TabInfo)) {
            return;
        }
        //?}
        if (RecipeFallbackConfig.shouldDisableRecipeBookAnimations()) {
            this.animationTime = 0.0F;
        }
    }

    //? if >=26.4 {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "extractContents", at = @At("TAIL"))
    *///?}
    private void recipe_fallback$showRecipeBookTabTooltip(
            GuiGraphicsExtractor guiGraphics,
            //? if <26.4 {
            /*
            int mouseX,
            int mouseY,
            float partialTick,
            *///?}
            CallbackInfo callbackInfo
    ) {
        //? if >=26.4 {
        ItemTabButton button = (ItemTabButton) (Object) this;
        if (!(button.tab() instanceof RecipeBookComponent.TabInfo tabInfo)) {
            return;
        }

        Component tooltip = RecipeBookTabTooltipHelper.tooltip(tabInfo.category());
        if (tooltip == null) {
            tooltip = tabInfo.name();
        }
        button.setTooltip(RecipeFallbackConfig.shouldShowRecipeBookTabTooltips() ? Tooltip.create(tooltip, null) : null);
        //?} else {
        /*
        if (!RecipeFallbackConfig.shouldShowRecipeBookTabTooltips()) {
            return;
        }

        if (!((AbstractWidget) (Object) this).isHoveredOrFocused()) {
            return;
        }

        ExtendedRecipeBookCategory category = this.getCategory();
        if (recipe_fallback$usesRbipTooltip(category)) {
            return;
        }

        Component tooltip = RecipeBookTabTooltipHelper.tooltip(category);
        if (tooltip == null) {
            return;
        }

        guiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font, tooltip, mouseX, mouseY);
        *///?}
    }

    @Unique
    private static Method recipe_fallback$findRbipCreativeTabGetter() {
        if (!recipe_fallback$rbipLoaded) {
            return null;
        }

        try {
            return Class.forName("dev.zenfyr.rbip.access.RecipeBookTabButtonDuck")
                    .getMethod("rbip$getCreativeTab");
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    @Unique
    private boolean recipe_fallback$usesRbipTooltip(ExtendedRecipeBookCategory category) {
        if (!recipe_fallback$rbipLoaded || category instanceof ModifiedRecipeBookCategory) {
            return false;
        }

        if (category == SearchRecipeBookCategory.CRAFTING) {
            return true;
        }

        if (recipe_fallback$rbipCreativeTabGetter == null) {
            return false;
        }

        try {
            return recipe_fallback$rbipCreativeTabGetter.invoke(this) != null;
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }
}
