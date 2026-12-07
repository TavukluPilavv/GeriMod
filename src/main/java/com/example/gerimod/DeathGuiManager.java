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
    private static final int HEAD_SLOT = 13;
    private static final int ARROW_SLOT = 53;

    private DeathGuiManager() {}

    public static void openSummaryMenu(ServerPlayerEntity player, DeathRecord record) {
        SimpleInventory inv = new SimpleInventory(27);

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponentTypes.PROFILE, new ProfileComponent(player.getGameProfile()));
        head.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("Ölüm Kaydı: " + record.victimName()).formatted(Formatting.GOLD, Formatting.BOLD));

        String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date(record.timestamp()));
        head.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Öldüren: " + record.killerName()).formatted(Formatting.RED),
                Text.literal("Saat: " + timeStr).formatted(Formatting.GRAY),
                Text.literal("Eşyaları açmak için SAĞ TIKLA").formatted(Formatting.YELLOW)
        )));

        inv.setStack(HEAD_SLOT, head);

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInv, p) -> new GenericContainerScreenHandler(
                        ScreenHandlerType.GENERIC_9X3, syncId, playerInv, inv, 3) {
                    @Override
                    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity clicker) {
                        if (slotIndex == HEAD_SLOT && actionType == SlotActionType.PICKUP && button == 1) {
                            if (clicker instanceof ServerPlayerEntity sp && !record.claimed().get()) {
                                openItemsMenu(sp, record);
                            }
                            return;
                        }
                    }

                    @Override
                    public ItemStack quickMove(PlayerEntity player, int slot) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean canUse(PlayerEntity player) {
                        return player.getUuid().equals(record.victimUuid());
                    }
                },
                Text.literal("Ölüm Menüsü")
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
                Text.literal("Envanterini Geri Al").formatted(Formatting.GREEN, Formatting.BOLD));
        arrow.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Tıklayınca tüm eşyaların envanterine gelir.").formatted(Formatting.GRAY)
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

                        if (slotIndex == ARROW_SLOT && actionType == SlotActionType.PICKUP) {
                            if (record.claimed().compareAndSet(false, true)) {
                                DeathStorage.remove(sp.getUuid());
                                for (ItemStack stack : record.items()) {
                                    ItemStack copy = stack.copy();
                                    if (!sp.getInventory().insertStack(copy)) {
                                        sp.dropItem(copy, false);
                                    }
                                }
                                sp.closeHandledScreen();
                                sp.sendMessage(Text.literal("Eşyaların geri verildi.").formatted(Formatting.GREEN), false);
                            } else {
                                sp.closeHandledScreen();
                            }
                        }
                    }

                    @Override
                    public ItemStack quickMove(PlayerEntity player, int slot) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean canUse(PlayerEntity player) {
                        return player.getUuid().equals(record.victimUuid()) && !record.claimed().get();
                    }
                },
                Text.literal("Ölen Eşyalar")
        ));
    }
}
