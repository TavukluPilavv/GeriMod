package com.example.gerimod;

import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.UUID;

public record DeathRecord(
        int deathIndex,
        UUID victimUuid,
        String victimName,
        String killerName,
        long timestamp,
        List<ItemStack> items
) {}

