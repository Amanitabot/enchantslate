/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Smoke tests for the two core mechanics. Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(EnchantSlate.MODID)
@PrefixGameTestTemplate(false)
public final class SlateGameTests {
    private SlateGameTests() {}

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void slatesAndRecipesExist(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (SlateType type : SlateType.values()) {
            ItemStack stack = EnchantSlate.slateStack(type);
            helper.assertTrue(stack.getItem() instanceof SlateItem, "missing item for " + type.id());
            helper.assertTrue(
                    level.getRecipeManager()
                            .byKey(ResourceLocation.fromNamespaceAndPath(EnchantSlate.MODID, type.itemId()))
                            .isPresent(),
                    "missing recipe for " + type.itemId());
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void slateOnlyAllowsItsEnchantments(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Holder<Enchantment> respiration = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.RESPIRATION);
        Holder<Enchantment> sharpness = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);
        Holder<Enchantment> infinity = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.INFINITY);

        ItemStack ocean = EnchantSlate.slateStack(SlateType.OCEAN);
        ItemStack utility = EnchantSlate.slateStack(SlateType.UTILITY);
        helper.assertTrue(ocean.supportsEnchantment(respiration), "ocean slate should allow respiration");
        helper.assertTrue(!ocean.supportsEnchantment(sharpness), "ocean slate must not allow sharpness");
        helper.assertTrue(utility.supportsEnchantment(infinity), "utility slate should allow treasure infinity");
        helper.assertTrue(ocean.isEnchantable(), "a blank slate should be enchantable");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void anvilAppliesSlateEnchantments(GameTestHelper helper) {
        Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        ItemStack slate = SlateItem.withStoredEnchantments(
                EnchantSlate.slateStack(SlateType.SHARPNESS),
                List.of(new EnchantmentInstance(sharpness, 3)));

        AnvilUpdateEvent event = new AnvilUpdateEvent(sword, slate, "", 0L, player);
        NeoForge.EVENT_BUS.post(event);

        helper.assertTrue(!event.isCanceled(), "anvil event was canceled");
        helper.assertTrue(event.getMaterialCost() == 1, "slate should be consumed");
        helper.assertTrue(event.getOutput().getEnchantmentLevel(sharpness) == 3, "sharpness was not applied");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void anvilRejectsConflictingEnchantment(GameTestHelper helper) {
        Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);
        Holder<Enchantment> smite = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SMITE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(smite, 5);
        ItemStack slate = SlateItem.withStoredEnchantments(
                EnchantSlate.slateStack(SlateType.SHARPNESS),
                List.of(new EnchantmentInstance(sharpness, 3)));

        AnvilUpdateEvent event = new AnvilUpdateEvent(sword, slate, "", 0L, player);
        NeoForge.EVENT_BUS.post(event);

        helper.assertTrue(event.isCanceled(), "conflicting sharpness should not be applied over smite");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void anvilRejectsEditedSlate(GameTestHelper helper) {
        Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        ItemStack editedOceanSlate = SlateItem.withStoredEnchantments(
                EnchantSlate.slateStack(SlateType.OCEAN),
                List.of(new EnchantmentInstance(sharpness, 3)));

        AnvilUpdateEvent event = new AnvilUpdateEvent(sword, editedOceanSlate, "", 0L, player);
        NeoForge.EVENT_BUS.post(event);

        helper.assertTrue(event.isCanceled(), "an edited slate must not bypass its allow-list");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void slateStoresOnlyAllowedEnchantments(GameTestHelper helper) {
        Holder<Enchantment> respiration = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.RESPIRATION);
        Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);
        ItemStack slate = EnchantSlate.slateStack(SlateType.OCEAN);
        ItemStack enchanted = ((SlateItem) slate.getItem()).applyEnchantments(
                slate,
                List.of(new EnchantmentInstance(respiration, 2), new EnchantmentInstance(sharpness, 3)));

        helper.assertTrue(SlateItem.getStoredEnchantments(enchanted).getLevel(respiration) == 2,
                "allowed enchantment was lost");
        helper.assertTrue(SlateItem.getStoredEnchantments(enchanted).getLevel(sharpness) == 0,
                "disallowed enchantment was stored");
        helper.assertTrue(!enchanted.isEnchantable(), "an enchanted slate must not be re-enchantable");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void slateSelectionStaysInsidePool(GameTestHelper helper) {
        int selected = 0;
        for (SlateType type : SlateType.values()) {
            ItemStack slate = EnchantSlate.slateStack(type);
            helper.assertTrue(slate.getEnchantmentValue() == SlateItem.ENCHANTABILITY,
                    "unexpected enchantability for " + type.id());
            for (int seed = 0; seed < 50; seed++) {
                List<EnchantmentInstance> result = SlateEnchanting.selectForSlate(
                        RandomSource.create(seed), slate, 50, helper.getLevel().registryAccess());
                selected += result.size();
                for (EnchantmentInstance instance : result) {
                    helper.assertTrue(
                            instance.enchantment.unwrapKey().filter(type.enchantments()::contains).isPresent(),
                            "selection for " + type.id() + " contained " + instance.enchantment.unwrapKey());
                }
            }
        }
        helper.assertTrue(selected > 0, "slate selection never produced an enchantment");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void lowMaxCostProtectionEnchantmentsAppear(GameTestHelper helper) {
        RandomSource random = RandomSource.create(1234567L);
        int featherFalling = 0;
        int projectileProtection = 0;

        for (int i = 0; i < 500; i++) {
            List<EnchantmentInstance> utility = SlateEnchanting.selectForSlate(
                    random, EnchantSlate.slateStack(SlateType.UTILITY), 30, helper.getLevel().registryAccess());
            List<EnchantmentInstance> projectile = SlateEnchanting.selectForSlate(
                    random, EnchantSlate.slateStack(SlateType.PROJECTILE), 30, helper.getLevel().registryAccess());

            if (utility.stream().anyMatch(instance -> instance.enchantment.is(Enchantments.FEATHER_FALLING))) {
                featherFalling++;
            }
            if (projectile.stream().anyMatch(instance -> instance.enchantment.is(Enchantments.PROJECTILE_PROTECTION))) {
                projectileProtection++;
            }
        }

        helper.assertTrue(featherFalling > 0, "Feather Falling never appeared");
        helper.assertTrue(projectileProtection > 0, "Projectile Protection never appeared");
        helper.succeed();
    }

    @GameTest(templateNamespace = EnchantSlate.MODID, template = "empty")
    public static void oceanSlateRecipeMatchesLivingCoral(GameTestHelper helper) {
        List<ItemStack> grid = new ArrayList<>(9);
        grid.add(new ItemStack(Items.TUBE_CORAL_BLOCK));
        grid.add(new ItemStack(Items.GOLD_INGOT));
        grid.add(new ItemStack(Items.GOLD_INGOT));
        grid.add(new ItemStack(Items.GOLD_INGOT));
        grid.add(new ItemStack(Items.LAPIS_LAZULI));
        for (int i = 5; i < 9; i++) {
            grid.add(ItemStack.EMPTY);
        }

        var recipe = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(3, 3, grid), helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "ocean slate recipe did not match");
        helper.assertTrue(
                recipe.get().value().getResultItem(helper.getLevel().registryAccess())
                        .is(EnchantSlate.slate(SlateType.OCEAN)),
                "ocean slate recipe returned the wrong item");
        helper.succeed();
    }
}
