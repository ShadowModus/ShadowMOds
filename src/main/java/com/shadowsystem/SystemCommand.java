package com.shadowsystem;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowSystem.ID)
public class SystemCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("system")
                .executes(SystemCommand::status)
                .then(Commands.literal("arise").executes(c -> {
                    Shadows.arise(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("dismiss").executes(c -> {
                    Shadows.dismiss(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("close").executes(c -> {
                    Gates.close(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("stat")
                        .then(stat("str"))
                        .then(stat("agi"))
                        .then(stat("vit"))));
    }

    private static LiteralArgumentBuilder<CommandSource> stat(String key) {
        return Commands.literal(key).then(Commands.argument("points", IntegerArgumentType.integer(1, 100))
                .executes(c -> spend(c, key)));
    }

    private static int spend(CommandContext<CommandSource> c, String key) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrException();
        CompoundNBT d = Hunter.data(p);
        int n = IntegerArgumentType.getInteger(c, "points");
        if (n > d.getInt("points")) {
            Hunter.say(p, "Не хватает очков. Есть: " + d.getInt("points"));
            return 0;
        }
        d.putInt("points", d.getInt("points") - n);
        d.putInt(key, d.getInt(key) + n);
        Hunter.applyStats(p);
        return status(c);
    }

    private static int status(CommandContext<CommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrException();
        CompoundNBT d = Hunter.data(p);
        int level = Hunter.level(p);
        Hunter.say(p, "Ранг " + Hunter.rank(level) + ", уровень " + level
                + ", опыт " + d.getInt("xp") + "/" + Hunter.xpNeeded(level));
        Hunter.say(p, "Сила " + d.getInt("str") + " | Ловкость " + d.getInt("agi") + " | Живучесть " + d.getInt("vit")
                + " | свободно " + d.getInt("points") + " | души " + d.getInt("souls"));
        Hunter.say(p, "Ежедневное: " + Events.dailyText(d));
        return 1;
    }
}
