package de.mcclient.mixin;

import de.mcclient.McClient;
import de.mcclient.modules.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;
        if (McClient.getInstance() == null) return;

        // NoFall: send onGround=true packet when about to land
        Module noFall = McClient.getInstance().getModuleManager().getByName("NoFall");
        if (noFall != null && noFall.isEnabled()) {
            if (player.fallDistance > 2.0f) {
                player.networkHandler.sendPacket(
                    new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly(true, player.horizontalCollision)
                );
            }
        }
    }

    @Inject(method = "hurtCamera", at = @At("HEAD"), cancellable = true)
    private void onHurtCam(float delta, CallbackInfo ci) {
        if (McClient.getInstance() == null) return;
        Module m = McClient.getInstance().getModuleManager().getByName("NoHurtCam");
        if (m != null && m.isEnabled()) ci.cancel();
    }
}
