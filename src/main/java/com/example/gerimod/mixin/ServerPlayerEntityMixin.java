package com.example.gerimod.mixin;

import com.example.gerimod.DeathRecord;
import com.example.gerimod.DeathStorage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {

    @Unique
    private boolean gerimod$savedOnThisDeath = false;

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void gerimod$saveInventoryBeforeDeath(DamageSource damageSource, CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (!(player.getWorld() instanceof ServerWorld)) {
            return;
        }

        PlayerInventory inv = player.getInventory();
        List<ItemStack> snapshot = new ArrayList<>();

        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                snapshot.add(stack.copy());
                inv.setStack(i, ItemStack.EMPTY);
            }
        }

        if (snapshot.isEmpty()) {
            gerimod$savedOnThisDeath = false;
            return;
        }

        String killerName = gerimod$resolveKillerName(player, damageSource);
        DeathRecord record = new DeathRecord(
                player.getUuid(),
                player.getName().getString(),
                killerName,
                System.currentTimeMillis(),
                snapshot,
                new AtomicBoolean(false)
        );

        DeathStorage.put(player.getUuid(), record);
        gerimod$savedOnThisDeath = true;
    }

    @Inject(method = "dropInventory", at = @At("HEAD"), cancellable = true)
    private void gerimod$cancelVanillaDropsWhenSaved(CallbackInfo ci) {
        if (gerimod$savedOnThisDeath) {
            gerimod$savedOnThisDeath = false;
            ci.cancel();
        }
    }

    @Unique
    private static String gerimod$resolveKillerName(ServerPlayerEntity victim, DamageSource source) {
        Entity attacker = source.getAttacker();
        if (attacker != null) {
            return attacker.getName().getString();
        }
        LivingEntity prime = victim.getPrimeAdversary();
        if (prime != null) {
            return prime.getName().getString();
        }
        return source.getType().msgId();
    }
}
