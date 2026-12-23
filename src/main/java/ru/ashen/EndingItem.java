package ru.ashen;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Две концовки: занять трон или погасить Сердце. */
public class EndingItem extends Item {
    private final boolean throne;

    public EndingItem(Settings settings, boolean throne) {
        super(settings);
        this.throne = throne;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        user.sendMessage(new TranslatableText(throne ? "ending.ashen.throne" : "ending.ashen.silence")
                .formatted(throne ? Formatting.RED : Formatting.AQUA), false);
        user.addStatusEffect(new StatusEffectInstance(throne ? StatusEffects.STRENGTH : StatusEffects.REGENERATION, 12000, 1));
        user.playSound(SoundEvents.BLOCK_BELL_RESONATE, 1f, 0.5f);
        stack.decrement(1);
        return TypedActionResult.consume(stack);
    }
}
