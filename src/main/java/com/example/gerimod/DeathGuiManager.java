package com.example.gerimod;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class DeathGuiManager {
    private static final int ARROW_SLOT = 53;

    private DeathGuiManager() {}

    public static void openDeathsMenu(ServerPlayerEntity player) {
        List<DeathRecord> records = DeathStorage.getAll(player.getUuid());
        SimpleInventory inv = new SimpleInventory(54);

        if (records.isEmpty()) {
            ItemStack info = new ItemStack(Items.BARRIER);
            info.set(DataComponentTypes.CUSTOM_NAME,
                    Text.literal("Henüz ölüm kaydı yok").formatted(Formatting.RED, Formatting.BOLD));
            info.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                    Text.literal("Öldüğünde kafaların burada listelenir.").formatted(Formatting.GRAY)
            )));
            inv.setStack(22, info);
        } else {
            int maxHeads = Math.min(records.size(), 54);
            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss", Locale.ROOT);
            for (int i = 0; i < maxHeads; i++) {
                DeathRecord rec = records.get(i);
                ItemStack head = new ItemStack(Items.PLAYER_HEAD);
                head.set(DataComponentTypes.PROFILE, new ProfileComponent(player.getGameProfile()));
                head.set(DataComponentTypes.CUSTOM_NAME,
                        Text.literal("#" + rec.deathIndex() + " - " + rec.victimName())
                                .formatted(Formatting.GOLD, Formatting.BOLD));

                String timeStr = fmt.format(new Date(rec.timestamp()));
                head.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                        Text.literal("Öldüren: " + rec.killerName()).formatted(Formatting.RED),
                        Text.literal("Saat: " + timeStr).formatted(Formatting.GRAY),
                        Text.literal("Eşyaları görmek için SAĞ TIKLA").formatted(Formatting.YELLOW)
                )));
                inv.setStack(i, head);
            }
        }

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInv, p) -> new GenericContainerScreenHandler(
                        ScreenHandlerType.GENERIC_9X6, syncId, playerInv, inv, 6) {
                    @Override
                    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
                        if (!(clicker instanceof ServerPlayerEntity sp)) {
                            return;
                        }
                        if (records.isEmpty()) {
                            return;
                        }
                        int maxHeads = Math.min(records.size(), 54);
                        if (slotIndex >= 0 && slotIndex < maxHeads && actionType == SlotActionType.PICKUP && button == 1) {
                            openItemsMenu(sp, records.get(slotIndex));
                        }
                    }

                    @Override
                    public ItemStack quickMove(PlayerEntity player, int slot) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean canUse(PlayerEntity player) {
                        return true;
                    }
                },
                Text.literal("Ölüm Kayıtları")
        ));
    }

    public static void openItemsMenu(ServerPlayerEntity player, DeathRecord record) {
        SimpleInventory inv = new SimpleInventory(54);

        List<ItemStack> items = record.items();
        int maxSlots = Math.min(items.size(), 45);
        for (int i = 0; i < maxSlots; i++) {
            inv.setStack(i, items.get(i).copy());
        }

        ItemStack arrow = new ItemStack(Items.ARROW);
        arrow.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("Eşyayı geri ver").formatted(Formatting.GREEN, Formatting.BOLD));
        arrow.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Tıklayınca eşyalar envanterine gelir.").formatted(Formatting.GRAY),
                Text.literal("Menüdeki eşyalar silinmez.").formatted(Formatting.AQUA)
        )));
        inv.setStack(ARROW_SLOT, arrow);

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInv, p) -> new GenericContainerScreenHandler(
                        ScreenHandlerType.GENERIC_9X6, syncId, playerInv, inv, 6) {
                    @Override
                    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
                        if (!(clicker instanceof ServerPlayerEntity sp)) {
                            return;
                        }

                        if (slotIndex == ARROW_SLOT) {
                            for (ItemStack stack : record.items()) {
                                ItemStack copy = stack.copy();
                                if (!sp.getInventory().insertStack(copy)) {
                                    sp.dropItem(copy, false);
                                }
                            }
                            sp.sendMessage(Text.literal("Eşyaların geri verildi.").formatted(Formatting.GREEN), false);
                        }
                    }

                    @Override
                    public ItemStack quickMove(PlayerEntity player, int slot) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean canUse(PlayerEntity player) {
                        return true;
                    }
                },
                Text.literal("Ölüm #" + record.deathIndex() + " Eşyaları")
        ));
    }
}
