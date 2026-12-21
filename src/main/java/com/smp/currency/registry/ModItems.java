package com.smp.currency.registry;

import com.smp.currency.SmpCurrencyMod;
import com.smp.currency.item.CoinItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    public static Item COPPER_COIN;
    public static Item SILVER_COIN;
    public static Item GOLD_COIN;
    public static Item PLATINUM_COIN;
    public static ItemGroup COIN_GROUP;

    public static void register() {
        PLATINUM_COIN = registerItem("platinum_coin", new CoinItem(
            new FabricItemSettings().maxCount(64).rarity(Rarity.RARE),
            1000L, null, "tooltip.smp_currency.platinum"));

        GOLD_COIN = registerItem("gold_coin", new CoinItem(
            new FabricItemSettings().maxCount(64).rarity(Rarity.UNCOMMON),
            100L, () -> PLATINUM_COIN, "tooltip.smp_currency.gold"));

        SILVER_COIN = registerItem("silver_coin", new CoinItem(
            new FabricItemSettings().maxCount(64).rarity(Rarity.COMMON),
            10L, () -> GOLD_COIN, "tooltip.smp_currency.silver"));

        COPPER_COIN = registerItem("copper_coin", new CoinItem(
            new FabricItemSettings().maxCount(64).rarity(Rarity.COMMON),
            1L, () -> SILVER_COIN, "tooltip.smp_currency.copper"));

        COIN_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(SmpCurrencyMod.MOD_ID, "coins"),
            FabricItemGroup.builder()
                .icon(() -> new ItemStack(GOLD_COIN))
                .displayName(Text.translatable("itemGroup.smp_currency.coins"))
                .entries((context, entries) -> {
                    entries.add(COPPER_COIN);
                    entries.add(SILVER_COIN);
                    entries.add(GOLD_COIN);
                    entries.add(PLATINUM_COIN);
                })
                .build()
        );
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(SmpCurrencyMod.MOD_ID, name), item);
    }
}
