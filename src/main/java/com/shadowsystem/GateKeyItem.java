package com.shadowsystem;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class GateKeyItem extends Item {
    private final int tier;

    public GateKeyItem(int tier, Properties props) {
        super(props);
        this.tier = tier;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && player instanceof ServerPlayerEntity) {
            if (!Gates.open((ServerPlayerEntity) player, tier)) return ActionResult.fail(stack);
            if (!player.abilities.instabuild) stack.shrink(1);
        }
        return ActionResult.success(stack);
    }
}
