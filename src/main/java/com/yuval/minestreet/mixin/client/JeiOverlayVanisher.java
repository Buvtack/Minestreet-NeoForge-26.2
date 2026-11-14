package com.yuval.minestreet.mixin.client;

import com.yuval.minestreet.client.MinestreetHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "mezz.jei.gui.overlay.IngredientListOverlay")
public class JeiOverlayVanisher {

    @Inject(
            method = "isListDisplayed",
            at = @At("HEAD"),
            cancellable = true
    )
    private void vanish(CallbackInfoReturnable<Boolean> cir) {
        if (MinestreetHelper.isTradingStation())
            cir.setReturnValue(false);
    }
}
