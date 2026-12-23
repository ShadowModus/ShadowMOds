package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Сгенерировано из описания кубов. */
public class SerpentModel extends EntityModel<VenomSerpent> {
    private final ModelRenderer head, hood, rightFang, leftFang, neck, seg0, seg1, seg2, seg3, seg4, seg5;

    public SerpentModel() {
        texWidth = 128;
        texHeight = 64;
        head = new ModelRenderer(this, 0, 0);
        head.setPos(0F, 14F, -10F);
        head.addBox(-4F, -4F, -8F, 8F, 7F, 9F);
        hood = new ModelRenderer(this, 35, 0);
        hood.setPos(0F, 0F, 0F);
        hood.addBox(-8F, -6F, -1F, 16F, 11F, 2F);
        head.addChild(hood);
        rightFang = new ModelRenderer(this, 72, 0);
        rightFang.setPos(0F, 0F, 0F);
        rightFang.addBox(-3F, 3F, -7F, 1F, 3F, 1F);
        head.addChild(rightFang);
        leftFang = new ModelRenderer(this, 77, 0);
        leftFang.setPos(0F, 0F, 0F);
        leftFang.addBox(2F, 3F, -7F, 1F, 3F, 1F);
        head.addChild(leftFang);
        neck = new ModelRenderer(this, 82, 0);
        neck.setPos(0F, 18F, -8F);
        neck.addBox(-3F, -5F, -2F, 6F, 8F, 5F);
        seg0 = new ModelRenderer(this, 0, 17);
        seg0.setPos(0F, 17F, -6F);
        seg0.addBox(-4F, 0F, 0F, 8F, 7F, 6F);
        seg1 = new ModelRenderer(this, 29, 17);
        seg1.setPos(0F, 17F, 0F);
        seg1.addBox(-4F, 0F, 0F, 8F, 7F, 6F);
        seg2 = new ModelRenderer(this, 58, 17);
        seg2.setPos(0F, 18F, 6F);
        seg2.addBox(-4F, 0F, 0F, 7F, 6F, 6F);
        seg3 = new ModelRenderer(this, 85, 17);
        seg3.setPos(0F, 19F, 12F);
        seg3.addBox(-3F, 0F, 0F, 6F, 5F, 6F);
        seg4 = new ModelRenderer(this, 0, 31);
        seg4.setPos(0F, 21F, 18F);
        seg4.addBox(-2F, 0F, 0F, 4F, 3F, 6F);
        seg5 = new ModelRenderer(this, 21, 31);
        seg5.setPos(0F, 22F, 24F);
        seg5.addBox(-1F, 0F, 0F, 2F, 2F, 6F);
    }

    @Override
    public void setupAnim(VenomSerpent mob, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * ((float) Math.PI / 180F);
        head.xRot = pitch * ((float) Math.PI / 180F) - MathHelper.sin(attackTime * (float) Math.PI) * 0.7F;
        head.y = 14F + MathHelper.sin(age * 0.12F) * 0.8F;
        ModelRenderer[] tailParts = {seg0, seg1, seg2, seg3, seg4, seg5};
        for (int i = 0; i < tailParts.length; i++) {
            tailParts[i].x = MathHelper.sin(age * 0.15F + swing - i * 0.9F) * (0.4F + amount) * i * 0.7F;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(ms, buffer, light, overlay, r, g, b, a);
        neck.render(ms, buffer, light, overlay, r, g, b, a);
        seg0.render(ms, buffer, light, overlay, r, g, b, a);
        seg1.render(ms, buffer, light, overlay, r, g, b, a);
        seg2.render(ms, buffer, light, overlay, r, g, b, a);
        seg3.render(ms, buffer, light, overlay, r, g, b, a);
        seg4.render(ms, buffer, light, overlay, r, g, b, a);
        seg5.render(ms, buffer, light, overlay, r, g, b, a);
    }
}
