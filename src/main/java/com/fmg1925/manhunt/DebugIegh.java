package com.fmg1925.manhunt;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LodestoneTrackerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

public class DebugIegh {
    @Unique
    public static PlayerEntity getRunnerDistance(ServerPlayerEntity user) {
        if (user.getWorld().getRegistryKey() != Runner.runnerEntity.getWorld().getRegistryKey()) {
            return null;
        }
        user.squaredDistanceTo(Runner.runnerEntity);
        return Runner.runnerEntity;
    }

    public static void updateCompassTarget(World world, PlayerEntity user, ItemStack stack) {
        if (Runner.runnerEntity == null) { stack.set(DataComponentTypes.CUSTOM_NAME, Text.of("There is no runner to track")); return; }
        if (!(user instanceof ServerPlayerEntity compassUser) || (!(world instanceof ServerWorld serverWorld))) return;

        try {
            NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
            PlayerEntity runner = getRunnerDistance(compassUser);
            if (runner != null) {
                if (nbtComponent != null && nbtComponent.copyNbt().contains("brujuladelmanjar")) {
                    GlobalPos targetPos = GlobalPos.create(
                            serverWorld.getRegistryKey(),
                            runner.getBlockPos()
                    );

                    LodestoneTrackerComponent tracker = new LodestoneTrackerComponent(
                            Optional.of(targetPos),
                            true
                    );

                    stack.set(DataComponentTypes.LODESTONE_TRACKER, tracker);
                    stack.set(DataComponentTypes.CUSTOM_NAME, Text.of("Tracking " + Runner.runnerName));
                }
            } else {
                stack.set(DataComponentTypes.CUSTOM_NAME, Text.of("Player is untrackeable or in another dimension"));
            }
        } catch (Exception e) {
            user.sendMessage(Text.of("§cCompass error: " + e.getMessage()), true);
        }
    }
}
