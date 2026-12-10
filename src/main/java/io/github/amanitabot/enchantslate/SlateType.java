/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.List;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * The ten slate types and the only enchantments each one may receive at an enchanting table.
 *
 * <p>The order of this enum is also the order used by the creative tab and by the recipe
 * advancement. Keeping the data in one place makes adding another slate (for example the
 * 1.26 spear enchantment {@code lunge}) a one-line change.</p>
 */
public enum SlateType {
    OCEAN("ocean", List.of(
            Enchantments.RESPIRATION,
            Enchantments.DEPTH_STRIDER,
            Enchantments.LURE)),
    UTILITY("utility", List.of(
            Enchantments.BANE_OF_ARTHROPODS,
            Enchantments.SILK_TOUCH,
            Enchantments.AQUA_AFFINITY,
            Enchantments.FEATHER_FALLING,
            Enchantments.INFINITY)),
    PROJECTILE("projectile", List.of(
            Enchantments.PROJECTILE_PROTECTION,
            Enchantments.POWER,
            Enchantments.MULTISHOT)),
    IMPACT("impact", List.of(
            Enchantments.KNOCKBACK,
            Enchantments.BLAST_PROTECTION,
            Enchantments.BREACH,
            Enchantments.PUNCH)),
    STABILITY("stability", List.of(
            Enchantments.PROTECTION,
            Enchantments.DENSITY,
            Enchantments.UNBREAKING)),
    SHARPNESS("sharpness", List.of(
            Enchantments.SHARPNESS,
            Enchantments.THORNS,
            Enchantments.IMPALING,
            Enchantments.PIERCING)),
    EXORCISM("exorcism", List.of(
            Enchantments.SMITE,
            Enchantments.CHANNELING)),
    AGILITY("agility", List.of(
            Enchantments.EFFICIENCY,
            // Enchantments.LUNGE is intentionally absent: it does not exist in 1.21.1.
            Enchantments.RIPTIDE,
            Enchantments.QUICK_CHARGE)),
    FIRE("fire", List.of(
            Enchantments.FIRE_ASPECT,
            Enchantments.FIRE_PROTECTION,
            Enchantments.FLAME)),
    LOOTING("looting", List.of(
            Enchantments.LOOTING,
            Enchantments.FORTUNE,
            Enchantments.LOYALTY,
            Enchantments.LUCK_OF_THE_SEA));

    private final String id;
    private final List<ResourceKey<Enchantment>> enchantments;

    SlateType(String id, List<ResourceKey<Enchantment>> enchantments) {
        this.id = id;
        this.enchantments = List.copyOf(enchantments);
    }

    /** The registry path, e.g. {@code ocean} for {@code enchantslate:ocean_slate}. */
    public String id() {
        return this.id;
    }

    /** The full item id, e.g. {@code ocean_slate}. */
    public String itemId() {
        return this.id + "_slate";
    }

    /** The translation key, e.g. {@code item.enchantslate.ocean_slate}. */
    public String translationKey() {
        return "item." + EnchantSlate.MODID + "." + itemId();
    }

    public List<ResourceKey<Enchantment>> enchantments() {
        return this.enchantments;
    }
}
