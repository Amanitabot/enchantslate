/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import io.github.amanitabot.enchantslate.SlateEnchanting;
import io.github.amanitabot.enchantslate.SlateItem;

/**
 * Replaces the vanilla enchanting-table pool for slates. The same method is used for the
 * three preview slots and for the actual click, so the preview and result stay consistent.
 */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Shadow
    @Final
    private RandomSource random;

    @Shadow
    @Final
    private DataSlot enchantmentSeed;

    @Inject(method = "getEnchantmentList", at = @At("HEAD"), cancellable = true)
    private void enchantslate$selectSlateEnchantments(RegistryAccess registryAccess, ItemStack stack, int slot, int cost,
            CallbackInfoReturnable<List<EnchantmentInstance>> callback) {
        if (stack.getItem() instanceof SlateItem) {
            this.random.setSeed((long) (this.enchantmentSeed.get() + slot));
            callback.setReturnValue(SlateEnchanting.selectForSlate(this.random, stack, cost, registryAccess));
        }
    }
}
