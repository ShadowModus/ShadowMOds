package ru.ashen.client;

import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.ashen.AshenMod;
import ru.ashen.entity.AbstractBoss;

public class BossRenderer<T extends AbstractBoss> extends MobEntityRenderer<T, BossModel<T>> {
    private final Identifier texture;
    private final float scale;

    public BossRenderer(EntityRenderDispatcher dispatcher, String id, int[][] spec, float scale) {
        super(dispatcher, new BossModel<T>(spec), 0.6f * scale);
        this.texture = AshenMod.id("textures/entity/" + id + ".png");
        this.scale = scale;
    }

    @Override
    protected void scale(T entity, MatrixStack matrices, float amount) {
        matrices.scale(scale, scale, scale);
    }

    @Override
    public Identifier getTexture(T entity) {
        return texture;
    }
}
