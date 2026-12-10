/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * Makes an enchanted slate behave like an enchanted book in an anvil.
 *
 * <p>NeoForge's {@link AnvilUpdateEvent} lets us provide the result and how many right-hand
 * items are consumed, so no mixin is needed for the anvil half of the mechanic. Vanilla's
 * anvil does not read {@code STORED_ENCHANTMENTS} from non-book items, which is why this
 * handler exists.</p>
 */
public final class SlateAnvilHandler {
    private static final long MAX_COST = 39L;

    private SlateAnvilHandler() {}

    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        // A slate is a carrier, never an anvil target. Renaming an empty slate (right slot
        // empty) is still allowed to fall through to vanilla behaviour.
        if (left.getItem() instanceof SlateItem) {
            if (!right.isEmpty()) {
                event.setCanceled(true);
            }
            return;
        }

        if (!(right.getItem() instanceof SlateItem)) {
            return;
        }
        SlateItem slate = (SlateItem) right.getItem();

        if (left.isEmpty() || left.getCount() != 1 || !left.isDamageableItem()) {
            event.setCanceled(true);
            return;
        }

        ItemEnchantments stored = SlateItem.getStoredEnchantments(right);
        if (stored.isEmpty()) {
            event.setCanceled(true);
            return;
        }

        ItemStack output = left.copy();
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(
                EnchantmentHelper.getEnchantmentsForCrafting(output));
        long cost = left.getOrDefault(DataComponents.REPAIR_COST, 0)
                + right.getOrDefault(DataComponents.REPAIR_COST, 0);
        boolean applied = false;

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stored.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();

            // Also guard against slates that were edited or created outside the enchanting table.
            if (!slate.allows(enchantment)) {
                continue;
            }
            if (!output.supportsEnchantment(enchantment)) {
                continue;
            }
            if (!EnchantmentHelper.isEnchantmentCompatible(enchantments.keySet(), enchantment)) {
                continue;
            }

            int currentLevel = enchantments.getLevel(enchantment);
            int incomingLevel = entry.getIntValue();
            int newLevel = currentLevel == incomingLevel
                    ? incomingLevel + 1
                    : Math.max(currentLevel, incomingLevel);
            newLevel = Math.min(newLevel, enchantment.value().getMaxLevel());

            if (newLevel <= currentLevel) {
                continue;
            }

            enchantments.set(enchantment, newLevel);
            applied = true;

            // Books cost half the enchantment's anvil cost, rounded up, per level.
            int anvilCost = Math.max(1, enchantment.value().getAnvilCost() / 2);
            cost += (long) anvilCost * newLevel;
        }

        if (!applied) {
            event.setCanceled(true);
            return;
        }

        String name = event.getName();
        if (name != null) {
            if (StringUtil.isBlank(name)) {
                if (output.has(DataComponents.CUSTOM_NAME)) {
                    output.remove(DataComponents.CUSTOM_NAME);
                    cost++;
                }
            } else {
                String filteredName = StringUtil.filterText(name);
                if (!filteredName.equals(output.getHoverName().getString())) {
                    output.set(DataComponents.CUSTOM_NAME, Component.literal(filteredName));
                    cost++;
                }
            }
        }

        int repairCost = AnvilMenu.calculateIncreasedRepairCost(Math.max(
                left.getOrDefault(DataComponents.REPAIR_COST, 0),
                right.getOrDefault(DataComponents.REPAIR_COST, 0)));
        output.set(DataComponents.REPAIR_COST, repairCost);
        EnchantmentHelper.setEnchantments(output, enchantments.toImmutable());

        event.setOutput(output);
        event.setXpCost((int) Math.max(1L, Math.min(cost, MAX_COST)));
        event.setMaterialCost(1);
    }
}
