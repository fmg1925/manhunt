package com.fmg1925.manhunt;

import net.minecraft.entity.player.PlayerEntity;
import java.util.UUID;

public class Runner {
    public static UUID runnerUUID = null;
    public static String runnerName = null;
    public static PlayerEntity runnerEntity = null;

    public static void setRunner(UUID playerUUID, String name, PlayerEntity playerEntity) {
        runnerUUID = playerUUID;
        runnerName = name;
        runnerEntity = playerEntity;
        Hunters.removeHunter(playerUUID);
    }

    public static void removeRunner() {
        runnerUUID = null;
        runnerName = null;
        runnerEntity = null;
    }
}