/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Enchanting-table selection for slates.
 *
 * <p>Vanilla's pool selection applies each enchantment's {@code max_cost}. That is why
 * low-cap enchantments such as Feather Falling (max level IV costs at most 29) and Projectile
 * Protection (max level IV costs at most 27) are filtered out once a level-30 table produces
 * an effective level above 29. Slates deliberately ignore the upper cost cap: the highest
 * level whose minimum cost is affordable is used instead, so every allowed enchantment can
 * still appear at a high-power table.</p>
 */
public final class SlateEnchanting {
    private SlateEnchanting() {}

    public static List<EnchantmentInstance> selectForSlate(RandomSource random, ItemStack stack, int cost, RegistryAccess registryAccess) {
        if (!(stack.getItem() instanceof SlateItem slate)) {
            throw new IllegalArgumentException("selectForSlate called with a non-slate stack: " + stack);
        }

        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        if (enchantable == null) {
            return List.of();
        }

        int value = enchantable.value();
        int effectiveLevel = cost + 1 + random.nextInt(value / 4 + 1) + random.nextInt(value / 4 + 1);
        float spread = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        effectiveLevel = Mth.clamp(Math.round(effectiveLevel + effectiveLevel * spread), 1, Integer.MAX_VALUE);

        List<EnchantmentInstance> candidates = new ArrayList<>();
        for (var key : slate.getType().enchantments()) {
            Holder<Enchantment> holder = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
            Enchantment enchantment = holder.value();

            for (int level = enchantment.getMaxLevel(); level >= enchantment.getMinLevel(); level--) {
                if (effectiveLevel >= enchantment.getMinCost(level)) {
                    candidates.add(new EnchantmentInstance(holder, level));
                    break;
                }
            }
        }

        List<EnchantmentInstance> result = new ArrayList<>();
        if (candidates.isEmpty()) {
            return result;
        }

        WeightedRandom.getRandomItem(random, candidates, EnchantmentInstance::weight)
                .ifPresent(result::add);

        while (random.nextInt(50) <= effectiveLevel) {
            if (!result.isEmpty()) {
                EnchantmentHelper.filterCompatibleEnchantments(candidates, result.getLast());
            }
            if (candidates.isEmpty()) {
                break;
            }

            WeightedRandom.getRandomItem(random, candidates, EnchantmentInstance::weight)
                    .ifPresent(result::add);
            effectiveLevel /= 2;
        }

        // Match vanilla book behaviour: a book never keeps every enchantment it rolled.
        if (result.size() > 1) {
            result.remove(random.nextInt(result.size()));
        }
        return result;
    }
}
