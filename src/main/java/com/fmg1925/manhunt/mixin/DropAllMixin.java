package com.fmg1925.manhunt.mixin;

import com.fmg1925.manhunt.Hunters;
import com.fmg1925.manhunt.Runner;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

@Mixin(PlayerInventory.class)
public class DropAllMixin {
    @Unique
    private final PlayerInventory playerInv = (PlayerInventory) (Object) this;

    /**
     * @author iegh
     * @reason iegh
     */
    @Overwrite
    public void dropAll() {
        for (ItemStack item : this.playerInv.main) {
            if (item != null) {
                NbtComponent nbt = item.get(DataComponentTypes.CUSTOM_DATA);
                boolean isCompass = (nbt != null && nbt.copyNbt().contains("brujuladelmanjar"));
                UUID playerUuid = this.playerInv.player.getUuid();

                if (isCompass) {
                    if (Runner.runnerUUID != playerUuid) {
                        Hunters.addHunter(playerUuid);
                    }
                } else {
                    this.playerInv.player.dropItem(item, true, false);
                }
            }
        }

        if (!this.playerInv.offHand.isEmpty()) {
            ItemStack item = this.playerInv.offHand.getFirst();
            NbtComponent nbt = item.get(DataComponentTypes.CUSTOM_DATA);
            boolean isCompass = (nbt != null && nbt.copyNbt().contains("brujuladelmanjar"));
            UUID playerUuid = this.playerInv.player.getUuid();

            if (isCompass) {
                if (Runner.runnerUUID != playerUuid) {
                    Hunters.addHunter(playerUuid);
                }
            } else {
                this.playerInv.player.dropItem(item, true, false);
            }
        }
    }
}