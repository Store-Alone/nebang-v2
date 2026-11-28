package com.example.autochop.util;

import com.example.autochop.AutoChopConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Set;

public final class InventoryHelper {
    private InventoryHelper() {}

    private static final int MAIN_SIZE = 36;

    private static final Set<Item> BAD_FOOD = Set.of(
            Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.PUFFERFISH, Items.POISONOUS_POTATO,
            Items.CHICKEN, Items.CHORUS_FRUIT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE,
            Items.SUSPICIOUS_STEW);

    public static boolean isUsableAxe(ItemStack s) {
        return !s.isEmpty()
                && s.isIn(ItemTags.AXES)
                && s.getMaxDamage() - s.getDamage() > AutoChopConfig.minAxeDurability;
    }

    /** Slot (0..35) axe dengan durability tersisa terbesar, atau -1. */
    public static int findBestAxeSlot(PlayerInventory inv) {
        int best = -1;
        int bestLeft = -1;
        for (int i = 0; i < MAIN_SIZE; i++) {
            ItemStack s = inv.getStack(i);
            if (!isUsableAxe(s)) continue;
            int left = s.getMaxDamage() - s.getDamage();
            if (left > bestLeft) {
                bestLeft = left;
                best = i;
            }
        }
        return best;
    }

    public static int findItemSlot(PlayerInventory inv, Item item) {
        for (int i = 0; i < MAIN_SIZE; i++) {
            if (inv.getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    public static boolean isGoodFood(ItemStack s) {
        if (s.isEmpty() || BAD_FOOD.contains(s.getItem())) return false;
        return s.get(DataComponentTypes.FOOD) != null;
    }

    public static int findFoodSlot(PlayerInventory inv) {
        int best = -1;
        int bestNutrition = -1;
        for (int i = 0; i < MAIN_SIZE; i++) {
            ItemStack s = inv.getStack(i);
            if (!isGoodFood(s)) continue;
            FoodComponent food = s.get(DataComponentTypes.FOOD);
            if (food != null && food.nutrition() > bestNutrition) {
                bestNutrition = food.nutrition();
                best = i;
            }
        }
        return best;
    }

    private static boolean isWantedDrop(ItemStack s) {
        return s.isIn(ItemTags.LOGS) || s.isIn(ItemTags.SAPLINGS)
                || s.isOf(Items.STICK) || s.isOf(Items.APPLE);
    }

    /** Penuh = tidak ada slot kosong DAN tidak ada tumpukan drop pohon yang masih muat. */
    public static boolean isInventoryFull(PlayerInventory inv) {
        for (int i = 0; i < MAIN_SIZE; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) return false;
            if (isWantedDrop(s) && s.getCount() < s.getMaxCount()) return false;
        }
        return true;
    }

    /** Pindahkan item di slot inventory ke slot hotbar yang sedang dipilih (atau pilih slotnya jika sudah di hotbar). */
    public static void moveToHotbar(MinecraftClient mc, ClientPlayerEntity p, int slot) {
        PlayerInventory inv = p.getInventory();
        if (slot < 0) return;
        if (slot < 9) {
            inv.setSelectedSlot(slot);
            return;
        }
        if (mc.interactionManager == null) return;
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot,
                inv.getSelectedSlot(), SlotActionType.SWAP, p);
    }
}
