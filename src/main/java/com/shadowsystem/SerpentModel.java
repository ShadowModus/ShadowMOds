package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Сгенерировано из описания кубов. */
public class SerpentModel extends EntityModel<VenomSerpent> {
    private final ModelRenderer head, snout, jaw, rightBrow, leftBrow, rightHorn, leftHorn, rightFang, leftFang, rightHood, leftHood, neck0, neck1, neck2, neck3, seg0, fin0, seg1, fin1, seg2, fin2, seg3, fin3, seg4, fin4, seg5, seg6;

    public SerpentModel() {
        texWidth = 256;
        texHeight = 64;
        head = new ModelRenderer(this, 0, 0);
        head.setPos(0F, -2F, -12F);
        head.addBox(-5F, -4F, -10F, 10F, 6F, 11F);
        snout = new ModelRenderer(this, 43, 0);
        snout.setPos(0F, 0F, -10F);
        snout.addBox(-3.5F, -2F, -4F, 7F, 4F, 4F);
        head.addChild(snout);
        jaw = new ModelRenderer(this, 66, 0);
        jaw.setPos(0F, 2F, -1F);
        jaw.addBox(-4F, 0F, -11F, 8F, 2F, 11F);
        jaw.xRot = 0.35F;
        jaw.yRot = 0F;
        jaw.zRot = 0F;
        head.addChild(jaw);
        rightBrow = new ModelRenderer(this, 105, 0);
        rightBrow.setPos(-4F, -4F, -7F);
        rightBrow.addBox(-1.5F, -1.5F, -3F, 3F, 2F, 7F);
        rightBrow.xRot = 0F;
        rightBrow.yRot = 0F;
        rightBrow.zRot = -0.2F;
        head.addChild(rightBrow);
        leftBrow = new ModelRenderer(this, 126, 0);
        leftBrow.setPos(4F, -4F, -7F);
        leftBrow.addBox(-1.5F, -1.5F, -3F, 3F, 2F, 7F);
        leftBrow.xRot = 0F;
        leftBrow.yRot = 0F;
        leftBrow.zRot = 0.2F;
        head.addChild(leftBrow);
        rightHorn = new ModelRenderer(this, 147, 0);
        rightHorn.setPos(-3F, -3F, -1F);
        rightHorn.addBox(-1F, -1F, 0F, 2F, 2F, 9F);
        rightHorn.xRot = 0.35F;
        rightHorn.yRot = -0.3F;
        rightHorn.zRot = 0F;
        head.addChild(rightHorn);
        leftHorn = new ModelRenderer(this, 170, 0);
        leftHorn.setPos(3F, -3F, -1F);
        leftHorn.addBox(-1F, -1F, 0F, 2F, 2F, 9F);
        leftHorn.xRot = 0.35F;
        leftHorn.yRot = 0.3F;
        leftHorn.zRot = 0F;
        head.addChild(leftHorn);
        rightFang = new ModelRenderer(this, 193, 0);
        rightFang.setPos(-3F, 2F, -11F);
        rightFang.addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F);
        head.addChild(rightFang);
        leftFang = new ModelRenderer(this, 198, 0);
        leftFang.setPos(3F, 2F, -11F);
        leftFang.addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F);
        head.addChild(leftFang);
        rightHood = new ModelRenderer(this, 203, 0);
        rightHood.setPos(-4F, 2F, 1F);
        rightHood.addBox(-8F, -6F, 0F, 8F, 14F, 2F);
        rightHood.xRot = 0F;
        rightHood.yRot = -0.35F;
        rightHood.zRot = 0F;
        head.addChild(rightHood);
        leftHood = new ModelRenderer(this, 224, 0);
        leftHood.setPos(4F, 2F, 1F);
        leftHood.addBox(0F, -6F, 0F, 8F, 14F, 2F);
        leftHood.xRot = 0F;
        leftHood.yRot = 0.35F;
        leftHood.zRot = 0F;
        head.addChild(leftHood);
        neck0 = new ModelRenderer(this, 0, 18);
        neck0.setPos(0F, 2F, -9F);
        neck0.addBox(-4F, -1F, -3F, 8F, 7F, 7F);
        neck1 = new ModelRenderer(this, 31, 18);
        neck1.setPos(0F, 7F, -8F);
        neck1.addBox(-4F, -1F, -3F, 8F, 7F, 7F);
        neck2 = new ModelRenderer(this, 62, 18);
        neck2.setPos(0F, 12F, -9F);
        neck2.addBox(-4F, -1F, -3F, 8F, 7F, 7F);
        neck3 = new ModelRenderer(this, 93, 18);
        neck3.setPos(0F, 16F, -7F);
        neck3.addBox(-4F, -1F, -3F, 8F, 7F, 7F);
        seg0 = new ModelRenderer(this, 124, 18);
        seg0.setPos(0F, 15F, -5F);
        seg0.addBox(-5.0F, 0F, 0F, 10F, 9F, 9F);
        fin0 = new ModelRenderer(this, 163, 18);
        fin0.setPos(0F, 0F, 3F);
        fin0.addBox(-0.5F, -3F, 0F, 1F, 3F, 4F);
        fin0.xRot = -0.3F;
        fin0.yRot = 0F;
        fin0.zRot = 0F;
        seg0.addChild(fin0);
        seg1 = new ModelRenderer(this, 174, 18);
        seg1.setPos(0F, 15F, 3F);
        seg1.addBox(-5.0F, 0F, 0F, 10F, 9F, 9F);
        fin1 = new ModelRenderer(this, 213, 18);
        fin1.setPos(0F, 0F, 3F);
        fin1.addBox(-0.5F, -3F, 0F, 1F, 3F, 4F);
        fin1.xRot = -0.3F;
        fin1.yRot = 0F;
        fin1.zRot = 0F;
        seg1.addChild(fin1);
        seg2 = new ModelRenderer(this, 0, 37);
        seg2.setPos(0F, 16F, 11F);
        seg2.addBox(-4.5F, 0F, 0F, 9F, 8F, 9F);
        fin2 = new ModelRenderer(this, 37, 37);
        fin2.setPos(0F, 0F, 3F);
        fin2.addBox(-0.5F, -3F, 0F, 1F, 3F, 4F);
        fin2.xRot = -0.3F;
        fin2.yRot = 0F;
        fin2.zRot = 0F;
        seg2.addChild(fin2);
        seg3 = new ModelRenderer(this, 48, 37);
        seg3.setPos(0F, 18F, 19F);
        seg3.addBox(-3.5F, 0F, 0F, 7F, 6F, 9F);
        fin3 = new ModelRenderer(this, 81, 37);
        fin3.setPos(0F, 0F, 3F);
        fin3.addBox(-0.5F, -3F, 0F, 1F, 3F, 4F);
        fin3.xRot = -0.3F;
        fin3.yRot = 0F;
        fin3.zRot = 0F;
        seg3.addChild(fin3);
        seg4 = new ModelRenderer(this, 92, 37);
        seg4.setPos(0F, 20F, 27F);
        seg4.addBox(-2.5F, 0F, 0F, 5F, 4F, 9F);
        fin4 = new ModelRenderer(this, 121, 37);
        fin4.setPos(0F, 0F, 3F);
        fin4.addBox(-0.5F, -3F, 0F, 1F, 3F, 4F);
        fin4.xRot = -0.3F;
        fin4.yRot = 0F;
        fin4.zRot = 0F;
        seg4.addChild(fin4);
        seg5 = new ModelRenderer(this, 132, 37);
        seg5.setPos(0F, 22F, 35F);
        seg5.addBox(-1.5F, 0F, 0F, 3F, 2F, 9F);
        seg6 = new ModelRenderer(this, 157, 37);
        seg6.setPos(0F, 22F, 43F);
        seg6.addBox(-1.0F, 0F, 0F, 2F, 2F, 9F);
    }

    @Override
    public void setupAnim(VenomSerpent mob, float swing, float amount, float age, float yaw, float pitch) {
        float hit = MathHelper.sin(attackTime * (float) Math.PI);
        float sway = MathHelper.sin(age * 0.08F);
        head.yRot = yaw * ((float) Math.PI / 180F);
        head.xRot = pitch * ((float) Math.PI / 180F) * 0.5F + hit * 0.5F;
        head.x = sway * 1.5F;
        head.y = -2F + MathHelper.sin(age * 0.11F) + hit * 6F;
        head.z = -12F - hit * 8F;
        jaw.xRot = 0.2F + hit * 0.8F;
        ModelRenderer[] neckParts = {neck0, neck1, neck2, neck3};
        for (int i = 0; i < neckParts.length; i++) {
            neckParts[i].x = sway * 1.5F * (4 - i) / 5F;
        }
        ModelRenderer[] tailParts = {seg0, seg1, seg2, seg3, seg4, seg5, seg6};
        for (int i = 1; i < tailParts.length; i++) {
            tailParts[i].x = MathHelper.sin(age * 0.12F + swing - i * 0.9F) * (0.5F + amount) * i * 0.6F;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(ms, buffer, light, overlay, r, g, b, a);
        neck0.render(ms, buffer, light, overlay, r, g, b, a);
        neck1.render(ms, buffer, light, overlay, r, g, b, a);
        neck2.render(ms, buffer, light, overlay, r, g, b, a);
        neck3.render(ms, buffer, light, overlay, r, g, b, a);
        seg0.render(ms, buffer, light, overlay, r, g, b, a);
        seg1.render(ms, buffer, light, overlay, r, g, b, a);
        seg2.render(ms, buffer, light, overlay, r, g, b, a);
        seg3.render(ms, buffer, light, overlay, r, g, b, a);
        seg4.render(ms, buffer, light, overlay, r, g, b, a);
        seg5.render(ms, buffer, light, overlay, r, g, b, a);
        seg6.render(ms, buffer, light, overlay, r, g, b, a);
    }
}
