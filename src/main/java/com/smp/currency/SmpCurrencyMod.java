package com.smp.currency;

import com.smp.currency.command.CurrencyCommands;
import com.smp.currency.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.recipe.Recipe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class SmpCurrencyMod implements ModInitializer {
    public static final String MOD_ID = "smp_currency";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final List<Identifier> BREAKDOWN_RECIPES = List.of(
        new Identifier(MOD_ID, "copper_from_silver"),
        new Identifier(MOD_ID, "silver_from_gold"),
        new Identifier(MOD_ID, "gold_from_platinum")
    );

    @Override
    public void onInitialize() {
        ModItems.register();
        CommandRegistrationCallback.EVENT.register(CurrencyCommands::register);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            unlockBreakdownRecipes(server, handler.player)
        );
        LOGGER.info("SMP Currency loaded (10 Copper = 1 Silver, 10 Silver = 1 Gold, 10 Gold = 1 Platinum).");
    }

    public static void unlockBreakdownRecipes(MinecraftServer server, ServerPlayerEntity player) {
        List<Recipe<?>> toUnlock = new ArrayList<>();
        for (Identifier id : BREAKDOWN_RECIPES) {
            server.getRecipeManager().get(id).ifPresent(toUnlock::add);
        }
        if (!toUnlock.isEmpty()) {
            player.unlockRecipes(toUnlock);
        }
    }
}
