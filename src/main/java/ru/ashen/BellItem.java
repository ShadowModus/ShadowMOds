package ru.ashen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.ashen.entity.WardenEntity;

public class BellItem extends Item {
    public BellItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        if (!world.getEntitiesByClass(WardenEntity.class, user.getBoundingBox().expand(64), e -> e.isAlive()).isEmpty()) {
            return TypedActionResult.fail(stack);
        }
        Vec3d look = user.getRotationVector();
        Vec3d flat = new Vec3d(look.x, 0, look.z).normalize().multiply(8);
        WardenEntity boss = AshenMod.WARDEN.create(world);
        boss.refreshPositionAndAngles(user.getX() + flat.x, user.getY(), user.getZ() + flat.z, user.yaw + 180, 0);
        if (!world.isSpaceEmpty(boss)) {
            user.sendMessage(new TranslatableText("message.ashen.no_space"), true);
            return TypedActionResult.fail(stack);
        }
        world.spawnEntity(boss);
        boss.playSound(SoundEvents.BLOCK_BELL_USE, 3.0f, 0.5f);
        user.sendMessage(new TranslatableText("dialog.ashen.ash_warden.intro").formatted(Formatting.GOLD), false);
        user.getItemCooldownManager().set(this, 100);
        return TypedActionResult.success(stack);
    }
}
