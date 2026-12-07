package com.example.gerimod;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class GeriMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("geri")
                        .requires(source -> source.isExecutedByPlayer())
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            DeathRecord record = DeathStorage.get(player.getUuid());
                            if (record == null || record.claimed().get()) {
                                player.sendMessage(
                                        Text.literal("Geri alınabilecek bir ölüm kaydın yok.").formatted(Formatting.RED),
                                        false
                                );
                                return 0;
                            }
                            DeathGuiManager.openSummaryMenu(player, record);
                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }
}
