package com.yuval.minestreet.mixin.client;

import com.buvtack.buvtackscore.client.gui.components.ModEntryList;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModEntryList.class)
public class ModEntryListMixin extends ModPanel {

    @Shadow
    private boolean focusEntryOnClick;

    public ModEntryListMixin(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Inject(
            method = "unfocusEntry",
            at = @At("HEAD"),
            cancellable = true
    )
    private void newUnfocusEntry(CallbackInfo ci) {
//        if (this.focusEntryOnClick)
//            ci.cancel();
    }
}
