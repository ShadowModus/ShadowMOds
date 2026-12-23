package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MobRender<T extends MobEntity, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation texture;
    private final float size;

    public MobRender(EntityRendererManager manager, M model, String name, float size) {
        super(manager, model, 0.5F * size);
        this.texture = new ResourceLocation(ShadowSystem.ID, "textures/entity/" + name + ".png");
        this.size = size;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return texture; }

    @Override
    protected void scale(T entity, MatrixStack ms, float partial) { ms.scale(size, size, size); }
}
