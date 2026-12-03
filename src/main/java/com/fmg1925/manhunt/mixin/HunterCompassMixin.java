package com.fmg1925.manhunt.mixin;

import com.fmg1925.manhunt.DebugIegh;
import com.fmg1925.manhunt.Runner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

@Mixin(CompassItem.class)
public class HunterCompassMixin {

    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true)
    private void manhunt$inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner,
                                       @Nullable EquipmentSlot slot, CallbackInfo ci) {
        CustomData data = itemStack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.copyTag().contains("brujuladelmanjar")) return; // brújula normal: vanilla

        ci.cancel();

        if (level.getGameTime() % 20 != 0) return;

        if (owner instanceof Player player) {
            if (Objects.equals(Runner.runnerUUID, player.getUUID())) {
                player.getInventory().removeItem(itemStack);
            } else {
                DebugIegh.updateCompassTarget(level, player, itemStack);
            }
        }
    }
}