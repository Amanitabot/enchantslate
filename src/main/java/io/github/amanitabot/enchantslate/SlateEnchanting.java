/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Enchanting-table selection for slates.
 *
 * <p>Vanilla only passes the {@code #minecraft:in_enchanting_table} tag, which excludes all
 * treasure enchantments. Several slates intentionally contain treasure enchantments (Infinity,
 * Loyalty, Luck of the Sea, ...), so the slate pool is built from the full enchantment registry
 * and filtered by the slate's own allow-list.</p>
 */
public final class SlateEnchanting {
    private SlateEnchanting() {}

    public static List<EnchantmentInstance> selectForSlate(RandomSource random, ItemStack stack, int cost, RegistryAccess registryAccess) {
        if (!(stack.getItem() instanceof SlateItem slate)) {
            throw new IllegalArgumentException("selectForSlate called with a non-slate stack: " + stack);
        }

        List<Holder<Enchantment>> candidates = slate.getType().enchantments().stream()
                .map(key -> (Holder<Enchantment>) registryAccess.registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key))
                .toList();

        List<EnchantmentInstance> result = EnchantmentHelper.selectEnchantment(random, stack, cost, candidates.stream());
        // Match vanilla book behaviour: a book never keeps every enchantment it rolled.
        if (result.size() > 1) {
            result.remove(random.nextInt(result.size()));
        }
        return result;
    }
}
