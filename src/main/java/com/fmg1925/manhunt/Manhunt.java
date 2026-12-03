package com.fmg1925.manhunt;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.Objects;
import java.util.UUID;

public class Manhunt implements ModInitializer {
    private static final String COMPASS_TAG = "brujuladelmanjar";

    private static ItemStack createCompass() {
        ItemStack compass = new ItemStack(Items.COMPASS);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(COMPASS_TAG, true);
        compass.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return compass;
    }

    private static boolean isHunterCompass(ItemStack stack) {
        if (!stack.is(Items.COMPASS)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(COMPASS_TAG);
    }

    // Recorre todos los slots (inventario, armadura y offhand)
    private static boolean hasHunterCompass(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (isHunterCompass(player.getInventory().getItem(i))) return true;
        }
        return false;
    }

    @Override
    public void onInitialize() {
        ServerPlayerEvents.AFTER_RESPAWN.register((_, newPlayer, alive) -> {
            UUID id = newPlayer.getUUID();
            if (!alive && Objects.equals(id, Runner.runnerUUID)) {
                Hunters.removeHunter(id);
                Runner.runnerEntity = newPlayer;
            } else if (!alive && Hunters.getHunters().contains(id)) {
                newPlayer.getInventory().add(createCompass());
            }
        });

        ServerPlayerEvents.JOIN.register(player -> {
            if (Objects.equals(player.getUUID(), Runner.runnerUUID)) {
                Runner.setRunner(player.getUUID(), player.getName().getString(), player);
            }
        });

        ServerPlayerEvents.LEAVE.register(player -> {
            if (Objects.equals(player.getUUID(), Runner.runnerUUID)) {
                Runner.removeRunner();
            }
        });

        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, _, _) -> {
            if (Objects.equals(player.getUUID(), Runner.runnerUUID)) {
                Runner.setRunner(player.getUUID(), player.getName().getString(), player);
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
                dispatcher.register(Commands.literal("manhunt")
                        .then(Commands.literal("setrunner")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("runner", EntityArgument.player())
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "runner");
                                            UUID playerUUID = target.getUUID();

                                            if (Objects.equals(Runner.runnerUUID, playerUUID)) {
                                                context.getSource().sendSuccess(() -> Component.literal("Player is already a runner"), true);
                                                return 0;
                                            }

                                            Hunters.removeHunter(playerUUID);
                                            Runner.setRunner(playerUUID, target.getName().getString(), target);
                                            context.getSource().sendSuccess(() -> Component.literal("Set new runner: " + target.getName().getString()), true);
                                            return 1;
                                        })
                                )
                        )
                        .then(Commands.literal("removerunner")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .then(Commands.argument("runner", EntityArgument.player())
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "runner");
                                            if (Objects.equals(Runner.runnerUUID, target.getUUID())) {
                                                Runner.removeRunner();
                                                context.getSource().sendSuccess(() -> Component.literal("Removed runner: " + target.getName().getString()), true);
                                            } else {
                                                context.getSource().sendSuccess(() -> Component.literal("Player is not the runner"), true);
                                            }
                                            return 1;
                                        })
                                )
                        )
                        .then(Commands.literal("whostherunner").executes(context -> {
                            if (Runner.runnerUUID == null) {
                                context.getSource().sendSuccess(() -> Component.literal("There is no runner"), false);
                                return 0;
                            }
                            context.getSource().sendSuccess(() -> Component.literal("Runner is " + Runner.runnerName), false);
                            return 1;
                        }))
                        .then(Commands.literal("getcompass").executes(context -> {
                            ServerPlayer player = context.getSource().getPlayer();
                            if (player == null) return 0;

                            if (Objects.equals(Runner.runnerUUID, player.getUUID())) {
                                context.getSource().sendSuccess(() -> Component.literal("You can't track yourself"), false);
                                return 0;
                            }

                            if (hasHunterCompass(player)) {
                                context.getSource().sendSuccess(() -> Component.literal("You already have the compass"), false);
                                return 0;
                            }

                            player.getInventory().add(createCompass());
                            Hunters.addHunter(player.getUUID());
                            context.getSource().sendSuccess(() -> Component.literal("Given hunter's compass"), false);
                            return 1;
                        }))
                )
        );
    }
}