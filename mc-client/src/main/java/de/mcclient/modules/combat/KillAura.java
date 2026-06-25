package de.mcclient.modules.combat;

import de.mcclient.modules.Module;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class KillAura extends Module {

    private float range = 4.0f;

    public KillAura() {
        super("KillAura", "Greift automatisch nahe Gegner an (nur Mobs, kein Friendly Fire)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        mc.world.getEntitiesByClass(LivingEntity.class,
                mc.player.getBoundingBox().expand(range), e -> {
                    if (e == mc.player) return false;
                    if (e instanceof PlayerEntity) return false; // kein PvP
                    return e.isAlive() && !e.isInvulnerable();
                }).stream().findFirst().ifPresent(target -> {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        });
    }

    public float getRange() { return range; }
    public void setRange(float range) { this.range = Math.min(6.0f, Math.max(1.0f, range)); }
}
