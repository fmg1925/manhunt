package com.fmg1925.manhunt;

import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class DebugIegh {
    public static Player getRunnerDistance(ServerPlayer user) {
        if (user.level() != Runner.runnerEntity.level()) {
            return null;
        }
        return Runner.runnerEntity;
    }

    public static void updateCompassTarget(Level level, Player user, ItemStack stack) {
        if (Runner.runnerEntity == null) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal("There is no runner to track"));
            return;
        }
        if (!(user instanceof ServerPlayer compassUser) || !(level instanceof ServerLevel serverLevel)) return;

        try {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            Player runner = getRunnerDistance(compassUser);
            if (runner != null) {
                if (customData != null && customData.copyTag().contains("brujuladelmanjar")) {
                    GlobalPos targetPos = GlobalPos.of(
                            serverLevel.dimension(),
                            runner.blockPosition()
                    );

                    LodestoneTracker tracker = new LodestoneTracker(
                            Optional.of(targetPos),
                            true
                    );

                    stack.set(DataComponents.LODESTONE_TRACKER, tracker);
                    stack.set(DataComponents.CUSTOM_NAME, Component.literal("Tracking " + Runner.runnerName));
                }
            } else {
                stack.set(DataComponents.CUSTOM_NAME, Component.literal("Player is untrackeable or in another dimension"));
            }
        } catch (Exception e) {
            compassUser.sendSystemMessage(
                    Component.literal("Compass error: " + e.getMessage()).withStyle(ChatFormatting.RED),
                    true
            );
        }
    }
}