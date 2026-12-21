package com.smp.currency.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class CoinItem extends Item {
    private final long copperValue;
    @Nullable
    private final Supplier<Item> nextTierSupplier;
    private final String tooltipKey;

    public CoinItem(Settings settings, long copperValue, @Nullable Supplier<Item> nextTierSupplier, String tooltipKey) {
        super(settings);
        this.copperValue = copperValue;
        this.nextTierSupplier = nextTierSupplier;
        this.tooltipKey = tooltipKey;
    }

    public long getCopperValue() {
        return copperValue;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (nextTierSupplier == null || !user.isSneaking()) {
            return TypedActionResult.pass(stack);
        }
        if (stack.getCount() < 10) {
            if (!world.isClient) {
                user.sendMessage(Text.translatable("message.smp_currency.need_ten").formatted(Formatting.RED), true);
            }
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient) {
            Item nextItem = nextTierSupplier.get();
            ItemStack upgraded = new ItemStack(nextItem, 1);
            stack.decrement(10);
            if (!user.getInventory().insertStack(upgraded)) {
                user.dropItem(upgraded, false);
            }
            user.getInventory().markDirty();
            world.playSound(null, user.getBlockPos(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.35f);
            user.sendMessage(Text.translatable("message.smp_currency.merged", upgraded.getName()).formatted(Formatting.GREEN), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable(tooltipKey).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.smp_currency.value", copperValue).formatted(Formatting.DARK_GRAY));
        if (nextTierSupplier != null) {
            tooltip.add(Text.translatable("tooltip.smp_currency.merge_hint").formatted(Formatting.YELLOW));
        }
    }
}
