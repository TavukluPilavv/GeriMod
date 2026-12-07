package com.example.gerimod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DeathStorage {
    private static final Map<UUID, DeathRecord> RECORDS = new ConcurrentHashMap<>();

    private DeathStorage() {}

    public static void put(UUID uuid, DeathRecord record) {
        RECORDS.put(uuid, record);
    }

    public static DeathRecord get(UUID uuid) {
        return RECORDS.get(uuid);
    }

    public static DeathRecord remove(UUID uuid) {
        return RECORDS.remove(uuid);
    }
}
