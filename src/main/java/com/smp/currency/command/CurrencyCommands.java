package com.smp.currency.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.smp.currency.registry.ModItems;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

public class CurrencyCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("tien")
            .executes(ctx -> showBalance(ctx.getSource().getPlayerOrThrow()))
            .then(CommandManager.literal("check")
                .executes(ctx -> showBalance(ctx.getSource().getPlayerOrThrow())))
            .then(CommandManager.literal("gom")
                .executes(ctx -> compactCoins(ctx.getSource().getPlayerOrThrow())))
            .then(CommandManager.literal("tach")
                .then(CommandManager.argument("loai", StringArgumentType.word())
                    .suggests((c, b) -> {
                        b.suggest("silver");
                        b.suggest("gold");
                        b.suggest("platinum");
                        return b.buildFuture();
                    })
                    .then(CommandManager.argument("so_luong", IntegerArgumentType.integer(1, 256))
                        .executes(ctx -> splitCoins(
                            ctx.getSource().getPlayerOrThrow(),
                            StringArgumentType.getString(ctx, "loai"),
                            IntegerArgumentType.getInteger(ctx, "so_luong")
                        ))))));
    }

    private static int showBalance(ServerPlayerEntity player) {
        long c = countItem(player.getInventory(), ModItems.COPPER_COIN);
        long s = countItem(player.getInventory(), ModItems.SILVER_COIN);
        long g = countItem(player.getInventory(), ModItems.GOLD_COIN);
        long p = countItem(player.getInventory(), ModItems.PLATINUM_COIN);
        long total = c + s * 10L + g * 100L + p * 1000L;

        player.sendMessage(Text.literal("[SMP Currency] ")
            .formatted(Formatting.GOLD)
            .append(Text.literal("Bạch kim: " + p + " | ").formatted(Formatting.AQUA))
            .append(Text.literal("Vàng: " + g + " | ").formatted(Formatting.YELLOW))
            .append(Text.literal("Bạc: " + s + " | ").formatted(Formatting.GRAY))
            .append(Text.literal("Đồng: " + c + " ").formatted(Formatting.WHITE))
            .append(Text.literal("(Tổng = " + total + " Đồng)").formatted(Formatting.GREEN)));
        return 1;
    }

    private static int compactCoins(ServerPlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        long total = 0L;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            if (st.isOf(ModItems.COPPER_COIN)) {
                total += st.getCount();
                inv.setStack(i, ItemStack.EMPTY);
            } else if (st.isOf(ModItems.SILVER_COIN)) {
                total += st.getCount() * 10L;
                inv.setStack(i, ItemStack.EMPTY);
            } else if (st.isOf(ModItems.GOLD_COIN)) {
                total += st.getCount() * 100L;
                inv.setStack(i, ItemStack.EMPTY);
            } else if (st.isOf(ModItems.PLATINUM_COIN)) {
                total += st.getCount() * 1000L;
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        if (total <= 0L) {
            player.sendMessage(Text.literal("[SMP Currency] Bạn không có đồng xu nào trong túi!").formatted(Formatting.RED));
            return 0;
        }
        long p = total / 1000L;
        long rem = total % 1000L;
        long g = rem / 100L;
        rem %= 100L;
        long s = rem / 10L;
        long c = rem % 10L;

        giveStacks(player, ModItems.PLATINUM_COIN, p);
        giveStacks(player, ModItems.GOLD_COIN, g);
        giveStacks(player, ModItems.SILVER_COIN, s);
        giveStacks(player, ModItems.COPPER_COIN, c);
        inv.markDirty();
        player.playerScreenHandler.syncState();
        player.getWorld().playSound(null, player.getBlockPos(),
            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, 1.3f);

        player.sendMessage(Text.literal("[SMP Currency] Đã gom thành: " + p + " Bạch kim, " + g + " Vàng, " + s + " Bạc, " + c + " Đồng.")
            .formatted(Formatting.GREEN));
        return 1;
    }

    private static int splitCoins(ServerPlayerEntity player, String rawType, int amount) {
        String key = rawType.toLowerCase(Locale.ROOT);
        Item source;
        Item target;
        String label;
        switch (key) {
            case "silver", "bac" -> {
                source = ModItems.SILVER_COIN;
                target = ModItems.COPPER_COIN;
                label = "Bạc → " + (amount * 10) + " Đồng";
            }
            case "gold", "vang" -> {
                source = ModItems.GOLD_COIN;
                target = ModItems.SILVER_COIN;
                label = "Vàng → " + (amount * 10) + " Bạc";
            }
            case "platinum", "bachkim" -> {
                source = ModItems.PLATINUM_COIN;
                target = ModItems.GOLD_COIN;
                label = "Bạch kim → " + (amount * 10) + " Vàng";
            }
            default -> {
                player.sendMessage(Text.literal("[SMP Currency] Dùng: /tien tach <silver|gold|platinum> <số_lượng>").formatted(Formatting.RED));
                return 0;
            }
        }
        if (countItem(player.getInventory(), source) < amount) {
            player.sendMessage(Text.literal("[SMP Currency] Không đủ xu để tách (" + amount + ").").formatted(Formatting.RED));
            return 0;
        }
        removeItem(player.getInventory(), source, amount);
        giveStacks(player, target, amount * 10L);
        player.getInventory().markDirty();
        player.playerScreenHandler.syncState();
        player.getWorld().playSound(null, player.getBlockPos(),
            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 0.9f);
        player.sendMessage(Text.literal("[SMP Currency] Đã tách " + amount + " " + label).formatted(Formatting.GREEN));
        return 1;
    }

    private static long countItem(PlayerInventory inv, Item item) {
        long count = 0L;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(item)) {
                count += st.getCount();
            }
        }
        return count;
    }

    private static void removeItem(PlayerInventory inv, Item item, int amount) {
        int remaining = amount;
        for (int i = 0; i < inv.size() && remaining > 0; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(item)) {
                int take = Math.min(remaining, st.getCount());
                st.decrement(take);
                remaining -= take;
            }
        }
    }

    private static void giveStacks(ServerPlayerEntity player, Item item, long count) {
        while (count > 0) {
            int stackSize = (int) Math.min(64L, count);
            ItemStack out = new ItemStack(item, stackSize);
            if (!player.getInventory().insertStack(out)) {
                player.dropItem(out, false);
            }
            count -= stackSize;
        }
    }
}
