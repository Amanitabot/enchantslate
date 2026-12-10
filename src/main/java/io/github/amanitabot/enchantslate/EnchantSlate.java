/*
 * Copyright (c) 2026 Amanitabot
 * SPDX-License-Identifier: MIT
 */
package io.github.amanitabot.enchantslate;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(EnchantSlate.MODID)
public class EnchantSlate {
    public static final String MODID = "enchantslate";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    private static final Map<SlateType, DeferredItem<SlateItem>> SLATES =
            Collections.synchronizedMap(new EnumMap<>(SlateType.class));

    static {
        for (SlateType type : SlateType.values()) {
            SLATES.put(type, ITEMS.registerItem(
                    type.itemId(),
                    properties -> new SlateItem(type, properties),
                    () -> new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.UNCOMMON)
                            .component(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                            .component(DataComponents.ENCHANTABLE, new Enchantable(SlateItem.ENCHANTABILITY))));
        }
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SLATE_TAB =
            CREATIVE_MODE_TABS.register("slates", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.enchantslate.slates"))
                    .withTabsBefore(CreativeModeTabs.INGREDIENTS)
                    .icon(() -> new ItemStack(slate(SlateType.OCEAN)))
                    .displayItems((parameters, output) -> {
                        for (SlateType type : SlateType.values()) {
                            output.accept(slate(type));
                        }
                    })
                    .build());

    public EnchantSlate(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(SlateAnvilHandler::onAnvilUpdate);
        LOGGER.info("Enchant Slate loaded with {} slate types", SlateType.values().length);
    }

    public static DeferredItem<SlateItem> slateItem(SlateType type) {
        return SLATES.get(type);
    }

    public static SlateItem slate(SlateType type) {
        return SLATES.get(type).get();
    }

    public static ItemStack slateStack(SlateType type) {
        return new ItemStack(slate(type));
    }
}
