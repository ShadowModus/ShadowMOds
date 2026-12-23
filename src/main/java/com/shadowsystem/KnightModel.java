package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Сгенерировано из описания кубов. */
public class KnightModel extends EntityModel<CrimsonKnight> {
    private final ModelRenderer head, body, rightArm, leftArm, rightLeg, leftLeg, plume, crest, rightPad, leftPad, cape, blade, guard;

    public KnightModel() {
        texWidth = 128;
        texHeight = 64;
        head = new ModelRenderer(this, 0, 0);
        head.setPos(0F, 0F, 0F);
        head.addBox(-4F, -8F, -4F, 8F, 8F, 8F);
        body = new ModelRenderer(this, 33, 0);
        body.setPos(0F, 0F, 0F);
        body.addBox(-4F, 0F, -2F, 8F, 12F, 4F);
        rightArm = new ModelRenderer(this, 58, 0);
        rightArm.setPos(-5F, 2F, 0F);
        rightArm.addBox(-3F, -2F, -2F, 4F, 12F, 4F);
        leftArm = new ModelRenderer(this, 75, 0);
        leftArm.setPos(5F, 2F, 0F);
        leftArm.addBox(-1F, -2F, -2F, 4F, 12F, 4F);
        rightLeg = new ModelRenderer(this, 92, 0);
        rightLeg.setPos(-2F, 12F, 0F);
        rightLeg.addBox(-2F, 0F, -2F, 4F, 12F, 4F);
        leftLeg = new ModelRenderer(this, 109, 0);
        leftLeg.setPos(2F, 12F, 0F);
        leftLeg.addBox(-2F, 0F, -2F, 4F, 12F, 4F);
        plume = new ModelRenderer(this, 0, 17);
        plume.setPos(0F, 0F, 0F);
        plume.addBox(-1F, -13F, -2F, 2F, 5F, 9F);
        head.addChild(plume);
        crest = new ModelRenderer(this, 23, 17);
        crest.setPos(0F, 0F, 0F);
        crest.addBox(-5F, -10F, -5F, 10F, 2F, 2F);
        head.addChild(crest);
        rightPad = new ModelRenderer(this, 48, 17);
        rightPad.setPos(0F, 0F, 0F);
        rightPad.addBox(-4F, -4F, -3F, 6F, 4F, 6F);
        rightArm.addChild(rightPad);
        leftPad = new ModelRenderer(this, 73, 17);
        leftPad.setPos(0F, 0F, 0F);
        leftPad.addBox(-2F, -4F, -3F, 6F, 4F, 6F);
        leftArm.addChild(leftPad);
        cape = new ModelRenderer(this, 98, 17);
        cape.setPos(0F, 0F, 0F);
        cape.addBox(-5F, 0F, 2F, 10F, 20F, 1F);
        body.addChild(cape);
        blade = new ModelRenderer(this, 0, 39);
        blade.setPos(0F, 0F, 0F);
        blade.addBox(-2F, 8F, -20F, 2F, 3F, 18F);
        rightArm.addChild(blade);
        guard = new ModelRenderer(this, 41, 39);
        guard.setPos(0F, 0F, 0F);
        guard.addBox(-3F, 7F, -3F, 4F, 5F, 1F);
        rightArm.addChild(guard);
    }

    @Override
    public void setupAnim(CrimsonKnight mob, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * ((float) Math.PI / 180F);
        head.xRot = pitch * ((float) Math.PI / 180F);
        rightLeg.xRot = MathHelper.cos(swing * 0.6662F) * 1.2F * amount;
        leftLeg.xRot = -rightLeg.xRot;
        leftArm.xRot = MathHelper.cos(swing * 0.6662F) * amount;
        rightArm.xRot = -leftArm.xRot - 0.15F - MathHelper.sin(attackTime * (float) Math.PI) * 1.8F;
        rightArm.zRot = 0.05F + MathHelper.sin(age * 0.07F) * 0.04F;
        leftArm.zRot = -rightArm.zRot;
        cape.xRot = 0.08F + amount * 0.9F + MathHelper.sin(age * 0.08F) * 0.03F;
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder buffer, int light, int overlay, float r, float g, float b, float a) {
        head.render(ms, buffer, light, overlay, r, g, b, a);
        body.render(ms, buffer, light, overlay, r, g, b, a);
        rightArm.render(ms, buffer, light, overlay, r, g, b, a);
        leftArm.render(ms, buffer, light, overlay, r, g, b, a);
        rightLeg.render(ms, buffer, light, overlay, r, g, b, a);
        leftLeg.render(ms, buffer, light, overlay, r, g, b, a);
    }
}
