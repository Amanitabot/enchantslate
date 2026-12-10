/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * A slate stores enchantments in {@link DataComponents#STORED_ENCHANTMENTS}, exactly like an
 * enchanted book, but remains its own item so its enchanting-table pool can be restricted.
 */
public class SlateItem extends Item {
    /** Books use 1; a higher value makes high-level offers practical for a single-use item. */
    public static final int ENCHANTABILITY = 15;

    private final SlateType type;

    public SlateItem(SlateType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public SlateType getType() {
        return this.type;
    }

    public boolean allows(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey()
                .map(this.type.enchantments()::contains)
                .orElse(false);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        // Only an empty slate may be placed in an enchanting table. Once it carries stored
        // enchantments it must go to an anvil instead of being enchanted again.
        return stack.getCount() == 1 && getStoredEnchantments(stack).isEmpty();
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getEnchantmentValue() {
        return ENCHANTABILITY;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return allows(enchantment);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return allows(enchantment);
    }

    @Override
    public ItemStack applyEnchantments(ItemStack stack, List<EnchantmentInstance> enchantments) {
        ItemStack result = stack.copyWithCount(1);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(getStoredEnchantments(result));
        for (EnchantmentInstance instance : enchantments) {
            if (allows(instance.enchantment)) {
                mutable.upgrade(instance.enchantment, instance.level);
            }
        }
        result.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
        return result;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !getStoredEnchantments(stack).isEmpty() || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        HolderLookup.Provider registries = context.registries();
        if (registries != null) {
            HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
            tooltipComponents.add(Component.translatable("tooltip.enchantslate.allowed")
                    .withStyle(ChatFormatting.GRAY));

            MutableComponent line = Component.empty();
            int count = 0;
            for (ResourceKey<Enchantment> key : this.type.enchantments()) {
                Component name = lookup.get(key)
                        .map(holder -> holder.value().description())
                        .orElseGet(() -> Component.literal(key.location().toString()));
                if (count > 0) {
                    line.append(Component.literal(" / "));
                }
                line.append(name.copy().withStyle(ChatFormatting.GRAY));
                count++;
                if (count == 3) {
                    tooltipComponents.add(line);
                    line = Component.empty();
                    count = 0;
                }
            }
            if (count > 0) {
                tooltipComponents.add(line);
            }
        }

        if (getStoredEnchantments(stack).isEmpty()) {
            tooltipComponents.add(Component.translatable("tooltip.enchantslate.usage")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltipComponents.add(Component.translatable("tooltip.enchantslate.enchanted")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public static ItemEnchantments getStoredEnchantments(ItemStack stack) {
        return stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    public static ItemStack withStoredEnchantments(ItemStack stack, List<EnchantmentInstance> enchantments) {
        ItemStack result = stack.copyWithCount(1);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(getStoredEnchantments(result));
        for (EnchantmentInstance instance : enchantments) {
            mutable.set(instance.enchantment, instance.level);
        }
        result.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
        return result;
    }
}
