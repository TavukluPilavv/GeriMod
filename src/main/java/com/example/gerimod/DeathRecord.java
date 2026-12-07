package com.example.gerimod;

import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public record DeathRecord(
        UUID victimUuid,
        String victimName,
        String killerName,
        long timestamp,
        List<ItemStack> items,
        AtomicBoolean claimed
) {}
