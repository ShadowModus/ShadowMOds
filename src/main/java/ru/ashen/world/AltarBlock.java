package ru.ashen.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import ru.ashen.AshenMod;
import ru.ashen.entity.WardenEntity;

/** Колокол на арене: звон пробуждает босса. */
public class AltarBlock extends Block {
    public AltarBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (world.getDifficulty() == Difficulty.PEACEFUL
                || !world.getEntitiesByClass(WardenEntity.class, player.getBoundingBox().expand(64), e -> e.isAlive()).isEmpty()) {
            player.sendMessage(new TranslatableText("message.ashen.silent"), true);
            return ActionResult.CONSUME;
        }
        WardenEntity boss = AshenMod.WARDEN.create(world);
        boss.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() - 5.5, 0, 0);
        world.spawnEntity(boss);
        world.playSound(null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 3f, 0.5f);
        player.sendMessage(new TranslatableText("dialog.ashen.warden.intro").formatted(Formatting.GOLD), false);
        return ActionResult.CONSUME;
    }
}
