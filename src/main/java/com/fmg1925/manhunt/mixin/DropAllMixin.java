package com.fmg1925.manhunt.mixin;

import com.fmg1925.manhunt.Hunters;
import com.fmg1925.manhunt.Runner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;
import java.util.UUID;

@Mixin(Inventory.class)
public abstract class DropAllMixin {
    @Shadow @Final public Player player;

    @Shadow public abstract int getContainerSize();
    @Shadow public abstract ItemStack getItem(int slot);

    @Inject(method = "dropAll", at = @At("HEAD"), cancellable = true)
    private void manhunt$dropAll(CallbackInfo ci) {
        UUID playerUuid = this.player.getUUID();

        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack item = this.getItem(i);
            if (item.isEmpty()) continue;

            CustomData data = item.get(DataComponents.CUSTOM_DATA);
            boolean isCompass = data != null && data.copyTag().contains("brujuladelmanjar");

            if (isCompass) {
                if (!Objects.equals(Runner.runnerUUID, playerUuid)) {
                    Hunters.addHunter(playerUuid);
                }
            } else {
                this.player.drop(item, true, false);
            }
        }

        ci.cancel();
    }
}