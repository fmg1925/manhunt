package com.fmg1925.manhunt;

import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class Runner {
    public static UUID runnerUUID = null;
    public static String runnerName = null;
    public static Player runnerEntity = null;

    public static void setRunner(UUID playerUUID, String name, Player player) {
        runnerUUID = playerUUID;
        runnerName = name;
        runnerEntity = player;
        Hunters.removeHunter(playerUUID);
    }

    public static void removeRunner() {
        runnerUUID = null;
        runnerName = null;
        runnerEntity = null;
    }
}