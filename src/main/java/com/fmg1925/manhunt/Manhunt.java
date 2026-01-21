package com.fmg1925.manhunt;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.permission.Permission;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.UUID;

public class Manhunt implements ModInitializer {
    private static final Permission OP_PERMS = new Permission.Level(PermissionLevel.fromLevel(2));
    @Override
    public void onInitialize() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive && newPlayer.getUuid() == Runner.runnerUUID) {
                Hunters.removeHunter(newPlayer.getUuid());
                Runner.runnerEntity = newPlayer;
            }
            else if (!alive && Hunters.getHunters().contains(newPlayer.getUuid())) {
                ItemStack compass = new ItemStack(Items.COMPASS);

                NbtCompound nbt = new NbtCompound();
                nbt.putBoolean("brujuladelmanjar", true);
                compass.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

                newPlayer.getInventory().insertStack(compass);
            }
        });

        ServerPlayerEvents.JOIN.register(player -> {
            if (player.getUuid() == Runner.runnerUUID) {
                Runner.setRunner(player.getUuid(), player.getName().getString(), player);
            }
        });
        ServerPlayerEvents.LEAVE.register((player) -> {
            if (player.getUuid() == Runner.runnerUUID) {
                Runner.removeRunner();
            }
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((serverPlayerEntity, oldDimension, newDimension) -> {
            if (serverPlayerEntity.getUuid() == Runner.runnerUUID) {
                Runner.setRunner(serverPlayerEntity.getUuid(), serverPlayerEntity.getName().getString(), serverPlayerEntity);
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("manhunt")
                        .then(CommandManager.literal("setrunner")
                                .requires(source -> source.getPermissions().hasPermission(OP_PERMS))
                                .then(CommandManager.argument("runner", EntityArgumentType.player())
                                        .executes(context -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "runner");
                                                UUID playerUUID = target.getUuid();

                                                if (Runner.runnerUUID == playerUUID) {
                                                    context.getSource().sendFeedback(() -> Text.of("Player is already a runner"), true);
                                                }

                                                if (Hunters.getHunters().contains(playerUUID)) {
                                                    Hunters.removeHunter(playerUUID);
                                                }

                                                Runner.setRunner(playerUUID, target.getName().getString(), target);
                                                context.getSource().sendFeedback(() -> Text.of("Set new runner: " + target.getName().getString()), true);
                                            return 1;
                                        })
                                )
                        )
                        .then(CommandManager.literal("removerunner")
                                .requires(source -> source.getPermissions().hasPermission(OP_PERMS))
                                .then(CommandManager.argument("runner", EntityArgumentType.player())
                                        .executes(context -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "runner");
                                                if (Runner.runnerUUID == target.getUuid()) {
                                                    Runner.removeRunner();
                                                    context.getSource().sendFeedback(() -> Text.of("Removed runner: " + target.getName().getString()), true);
                                                } else {
                                                    context.getSource().sendFeedback(() -> Text.of("Player is not the runner"), true);
                                                }
                                            return 1;
                                        })
                                )
                        )

                        .then(CommandManager.literal("whostherunner").executes(context -> {
                            if (Runner.runnerUUID == null) {
                                context.getSource().sendFeedback(() -> Text.of("There is no runner"), false);
                                return 0;
                            }
                            context.getSource().sendFeedback(() -> Text.of("Runner is " + Runner.runnerName), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("getcompass").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayer();

                            if (player != null) {
                                if (Runner.runnerUUID == player.getUuid()) {
                                    context.getSource().sendFeedback(() -> Text.of("You can't track yourself"), false);
                                    return 0;
                                }

                                for (ItemStack item : player.getInventory().getMainStacks()) {
                                    if (item.getItem() == Items.COMPASS) {
                                        NbtComponent data = item.get(DataComponentTypes.CUSTOM_DATA);
                                        if (data != null && data.copyNbt().contains("brujuladelmanjar")) {
                                            context.getSource().sendFeedback(() -> Text.of("You already have the compass"), false);
                                            return 0;
                                        }
                                    }
                                }

                                ItemStack offhand = player.getOffHandStack();
                                if (offhand.getItem() == Items.COMPASS) {
                                    NbtComponent data = offhand.get(DataComponentTypes.CUSTOM_DATA);
                                    if (data != null && data.copyNbt().contains("brujuladelmanjar")) {
                                        context.getSource().sendFeedback(() -> Text.of("You already have the compass"), false);
                                        return 0;
                                    }
                                }

                                ItemStack compass = new ItemStack(Items.COMPASS);
                                NbtCompound nbt = new NbtCompound();
                                nbt.putBoolean("brujuladelmanjar", true);
                                compass.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

                                player.getInventory().insertStack(compass);
                                Hunters.addHunter(player.getUuid());
                                context.getSource().sendFeedback(() -> Text.of("Given hunter's compass"), false);
                            }
                            return 1;
                        }))
                )
        );
    }
}