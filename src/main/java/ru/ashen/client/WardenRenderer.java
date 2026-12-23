package ru.ashen.client;

import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.ashen.AshenMod;
import ru.ashen.entity.WardenEntity;

public class WardenRenderer extends MobEntityRenderer<WardenEntity, WardenModel> {
    private static final Identifier TEXTURE = AshenMod.id("textures/entity/ash_warden.png");

    public WardenRenderer(EntityRenderDispatcher dispatcher) {
        super(dispatcher, new WardenModel(), 0.9f);
    }

    @Override
    protected void scale(WardenEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(1.4f, 1.4f, 1.4f);
    }

    @Override
    public Identifier getTexture(WardenEntity entity) {
        return TEXTURE;
    }
}
