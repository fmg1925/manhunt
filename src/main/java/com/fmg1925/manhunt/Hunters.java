package com.fmg1925.manhunt;

import java.util.ArrayList;
import java.util.UUID;

public class Hunters {
    private static final ArrayList<UUID> hunterList = new ArrayList<>();

    public static void addHunter(UUID uuid) {
        hunterList.add(uuid);
    }

    public static ArrayList<UUID> getHunters() {
        return hunterList;
    }

    public static void removeHunter(UUID uuid) { hunterList.remove(uuid); }
}