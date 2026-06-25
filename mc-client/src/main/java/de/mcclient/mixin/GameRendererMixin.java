package de.mcclient.mixin;

import de.mcclient.McClient;
import de.mcclient.modules.Module;
import de.mcclient.modules.render.Zoom;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @ModifyVariable(method = "getFov", at = @At("RETURN"), argsOnly = false)
    private double modifyFov(double fov) {
        if (McClient.getInstance() == null) return fov;
        Module zoomMod = McClient.getInstance().getModuleManager().getByName("Zoom");
        if (zoomMod != null && zoomMod.isEnabled() && Zoom.isZooming) {
            return Zoom.zoomFov;
        }
        return fov;
    }
}
