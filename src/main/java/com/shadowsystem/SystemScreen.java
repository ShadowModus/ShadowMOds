package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SystemScreen extends Screen {
    private static final int W = 260, H = 214;
    private static final int CYAN = 0xFF38C8FF, WHITE = 0xFFEAF8FF, GRAY = 0xFF7F9BB5, GOLD = 0xFFFFD45E;

    private CompoundNBT data;
    private int left, top, ticks;
    private Button str, agi, vit, arise, dismiss, close;

    private SystemScreen(CompoundNBT data) {
        super(new StringTextComponent("Система"));
        this.data = data;
    }

    public static void receive(CompoundNBT data, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SystemScreen) {
            ((SystemScreen) mc.screen).data = data;
            ((SystemScreen) mc.screen).updateButtons();
        } else if (open && mc.screen == null) {
            mc.setScreen(new SystemScreen(data));
        }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        str = addButton(new Flat(left + W - 34, top + 66, 20, 14, "+", b -> spend(Network.STR)));
        agi = addButton(new Flat(left + W - 34, top + 82, 20, 14, "+", b -> spend(Network.AGI)));
        vit = addButton(new Flat(left + W - 34, top + 98, 20, 14, "+", b -> spend(Network.VIT)));
        arise = addButton(new Flat(left + 12, top + H - 26, 76, 16, "Восстань!", b -> send(Network.ARISE, 0)));
        dismiss = addButton(new Flat(left + 92, top + H - 26, 76, 16, "Отозвать", b -> send(Network.DISMISS, 0)));
        close = addButton(new Flat(left + 172, top + H - 26, 76, 16, "Закрыть врата", b -> send(Network.CLOSE_GATE, 0)));
        updateButtons();
    }

    private void spend(int stat) { send(stat, hasShiftDown() ? 5 : 1); }

    private void send(int id, int amount) { Network.CHANNEL.sendToServer(new Network.Action(id, amount)); }

    private void updateButtons() {
        if (str == null) return;
        boolean points = data.getInt("points") > 0;
        str.active = points;
        agi.active = points;
        vit.active = points;
        arise.active = data.getBoolean("monarch") && data.getInt("souls") > 0 && data.getInt("shadows") < data.getInt("limit");
        dismiss.active = data.getInt("shadows") > 0;
        close.active = data.getInt("gate") != 0;
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) send(Network.REFRESH, 0);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ClientSetup.OPEN_KEY.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        renderBackground(ms);
        fill(ms, left - 3, top - 3, left + W + 3, top + H + 3, 0x3038C8FF);
        fill(ms, left, top, left + W, top + H, 0xE6061222);
        frame(ms, left, top, W, H, CYAN);
        frame(ms, left + 3, top + 3, W - 6, H - 6, 0x6038C8FF);

        drawCenteredString(ms, font, "СТАТУС", left + W / 2, top + 9, WHITE);
        fill(ms, left + 12, top + 20, left + W - 12, top + 21, CYAN);

        text(ms, "Уровень " + data.getInt("level"), 12, 27, WHITE);
        right(ms, "Ранг " + data.getString("rank"), 27, GOLD);
        text(ms, data.getBoolean("monarch") ? "Класс: Монарх теней" : "Класс: нет", 12, 38, GRAY);
        right(ms, "Очки: " + data.getInt("points"), 38, data.getInt("points") > 0 ? GOLD : GRAY);
        bar(ms, 50, data.getInt("xp"), data.getInt("need"), "Опыт " + data.getInt("xp") + " / " + data.getInt("need"));

        stat(ms, "Сила", data.getInt("str"), 69);
        stat(ms, "Ловкость", data.getInt("agi"), 85);
        stat(ms, "Живучесть", data.getInt("vit"), 101);

        fill(ms, left + 12, top + 117, left + W - 12, top + 118, 0x8038C8FF);
        boolean done = data.getBoolean("dailyDone");
        text(ms, "Ежедневное задание", 12, 123, WHITE);
        right(ms, done ? "выполнено" : "в процессе", 123, done ? 0xFF6CFF8A : GRAY);
        int killsNeed = data.getInt("killsNeed"), runNeed = data.getInt("runNeed");
        int kills = done ? killsNeed : Math.min(data.getInt("kills"), killsNeed);
        int run = done ? runNeed : Math.min((int) data.getDouble("run"), runNeed);
        bar(ms, 135, kills, killsNeed, "Монстры " + kills + " / " + killsNeed);
        bar(ms, 149, run, runNeed, "Бег " + run + " / " + runNeed + " м");

        text(ms, "Тени: " + data.getInt("shadows") + " / " + data.getInt("limit"), 12, 168, WHITE);
        right(ms, "Души: " + data.getInt("souls"), 168, WHITE);

        super.render(ms, mouseX, mouseY, partial);
    }

    private void text(MatrixStack ms, String s, int x, int y, int color) {
        drawString(ms, font, s, left + x, top + y, color);
    }

    private void right(MatrixStack ms, String s, int y, int color) {
        drawString(ms, font, s, left + W - 12 - font.width(s), top + y, color);
    }

    private void stat(MatrixStack ms, String name, int value, int y) {
        text(ms, name, 12, y, GRAY);
        text(ms, String.valueOf(value), 100, y, WHITE);
    }

    private void bar(MatrixStack ms, int y, int value, int max, String label) {
        int x = left + 12, w = W - 24;
        fill(ms, x, top + y, x + w, top + y + 11, 0xFF10233A);
        int filled = max <= 0 ? 0 : (int) ((w - 2) * Math.min(1D, value / (double) max));
        fill(ms, x + 1, top + y + 1, x + 1 + filled, top + y + 10, 0xFF1C6FB8);
        drawCenteredString(ms, font, label, left + W / 2, top + y + 2, WHITE);
    }

    private static void frame(MatrixStack ms, int x, int y, int w, int h, int color) {
        fill(ms, x, y, x + w, y + 1, color);
        fill(ms, x, y + h - 1, x + w, y + h, color);
        fill(ms, x, y, x + 1, y + h, color);
        fill(ms, x + w - 1, y, x + w, y + h, color);
    }

    private static class Flat extends Button {
        Flat(int x, int y, int w, int h, String label, IPressable press) {
            super(x, y, w, h, new StringTextComponent(label), press);
        }

        @Override
        public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partial) {
            int border = !active ? 0xFF34475C : isHovered() ? WHITE : CYAN;
            fill(ms, x, y, x + width, y + height, active && isHovered() ? 0xFF155A8C : 0xFF0B1C31);
            frame(ms, x, y, width, height, border);
            drawCenteredString(ms, Minecraft.getInstance().font, getMessage(), x + width / 2, y + (height - 8) / 2,
                    active ? WHITE : 0xFF55687D);
        }
    }
}
