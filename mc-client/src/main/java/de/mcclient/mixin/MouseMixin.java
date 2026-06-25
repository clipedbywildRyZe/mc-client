package de.mcclient.mixin;

import de.mcclient.McClient;
import de.mcclient.modules.Module;
import de.mcclient.modules.render.Zoom;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void onScroll(long window, double hDelta, double vDelta, CallbackInfo ci) {
        if (McClient.getInstance() == null) return;
        Module zoomMod = McClient.getInstance().getModuleManager().getByName("Zoom");
        if (zoomMod != null && zoomMod.isEnabled() && Zoom.isZooming) {
            Zoom.zoomFov = Math.max(1f, Math.min(30f, Zoom.zoomFov - (float) vDelta * 2));
            ci.cancel();
        }
    }
}
