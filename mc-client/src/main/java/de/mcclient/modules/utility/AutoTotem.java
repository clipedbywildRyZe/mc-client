package de.mcclient.modules.utility;

import de.mcclient.modules.Module;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

public class AutoTotem extends Module {
    public AutoTotem() {
        super("AutoTotem", "Hält automatisch einen Totem in der Offhand", Category.UTILITY);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        ItemStack offhand = mc.player.getOffHandStack();
        if (!offhand.isEmpty() && offhand.getItem() == Items.TOTEM_OF_UNDYING) return;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                // swap to offhand via hotbar interaction
                mc.player.getInventory().selectedSlot = i;
                break;
            }
        }
    }
}
