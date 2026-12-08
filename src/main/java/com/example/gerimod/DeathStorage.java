package com.example.gerimod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class DeathStorage {
    private static final Map<UUID, List<DeathRecord>> RECORDS = new ConcurrentHashMap<>();

    private DeathStorage() {}

    public static void add(UUID uuid, DeathRecord record) {
        RECORDS.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>()).add(record);
    }

    public static int nextIndex(UUID uuid) {
        List<DeathRecord> list = RECORDS.get(uuid);
        return list == null ? 1 : list.size() + 1;
    }

    public static List<DeathRecord> getAll(UUID uuid) {
        List<DeathRecord> list = RECORDS.get(uuid);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        List<DeathRecord> reversed = new ArrayList<>(list);
        Collections.reverse(reversed);
        return reversed;
    }
}
