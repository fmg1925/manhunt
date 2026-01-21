package com.fmg1925.manhunt.mixin;

import com.fmg1925.manhunt.DebugIegh;
import com.fmg1925.manhunt.Runner;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CompassItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CompassItem.class)
public class HunterCompassMixin extends Item {
    public HunterCompassMixin(Settings settings) {
        super(settings);
    }

    /**
     * @author iegh
     * @reason iegh
     */
    @Overwrite
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
        if (world.getTime() % 20 != 0) return;

        if (entity instanceof PlayerEntity player) {
            NbtComponent nbt = stack.get(DataComponentTypes.CUSTOM_DATA);
            if (nbt != null && nbt.copyNbt().getBoolean("brujuladelmanjar").isPresent()) {
                if (Runner.runnerUUID == player.getUuid()) {
                    player.getInventory().removeOne(stack);
                } else {
                    updateCompassTarget(world, player, stack);
                }
            }
        }
    }

    @Unique
    private void updateCompassTarget(World world, PlayerEntity user, ItemStack stack) {
        DebugIegh.updateCompassTarget(world, user, stack);
    }
}