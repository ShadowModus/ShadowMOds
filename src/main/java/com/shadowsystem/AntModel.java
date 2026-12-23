package com.shadowsystem;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Сгенерировано из описания кубов. */
public class AntModel extends EntityModel<AntKing> {
    private final ModelRenderer head, body, rightArm, leftArm, rightLeg, leftLeg, crown, rightHorn, leftHorn, rightJaw, leftJaw, tail, rightWing, leftWing;

    public AntModel() {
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
        crown = new ModelRenderer(this, 0, 17);
        crown.setPos(0F, 0F, 0F);
        crown.addBox(-3F, -10F, -3F, 6F, 2F, 6F);
        head.addChild(crown);
        rightHorn = new ModelRenderer(this, 25, 17);
        rightHorn.setPos(0F, 0F, 0F);
        rightHorn.addBox(-4F, -15F, -3F, 1F, 7F, 1F);
        head.addChild(rightHorn);
        leftHorn = new ModelRenderer(this, 30, 17);
        leftHorn.setPos(0F, 0F, 0F);
        leftHorn.addBox(3F, -15F, -3F, 1F, 7F, 1F);
        head.addChild(leftHorn);
        rightJaw = new ModelRenderer(this, 35, 17);
        rightJaw.setPos(0F, 0F, 0F);
        rightJaw.addBox(-4F, -2F, -7F, 2F, 2F, 3F);
        head.addChild(rightJaw);
        leftJaw = new ModelRenderer(this, 46, 17);
        leftJaw.setPos(0F, 0F, 0F);
        leftJaw.addBox(2F, -2F, -7F, 2F, 2F, 3F);
        head.addChild(leftJaw);
        tail = new ModelRenderer(this, 57, 17);
        tail.setPos(0F, 10F, 2F);
        tail.addBox(-3F, -2F, 0F, 6F, 6F, 11F);
        body.addChild(tail);
        rightWing = new ModelRenderer(this, 92, 17);
        rightWing.setPos(-2F, 2F, 2F);
        rightWing.addBox(-12F, -1F, 0F, 12F, 18F, 0F);
        body.addChild(rightWing);
        leftWing = new ModelRenderer(this, 0, 36);
        leftWing.setPos(2F, 2F, 2F);
        leftWing.addBox(0F, -1F, 0F, 12F, 18F, 0F);
        body.addChild(leftWing);
    }

    @Override
    public void setupAnim(AntKing mob, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * ((float) Math.PI / 180F);
        head.xRot = pitch * ((float) Math.PI / 180F);
        rightLeg.xRot = MathHelper.cos(swing * 0.6662F) * 1.2F * amount;
        leftLeg.xRot = -rightLeg.xRot;
        leftArm.xRot = MathHelper.cos(swing * 0.6662F) * amount;
        rightArm.xRot = -leftArm.xRot - 0.15F - MathHelper.sin(attackTime * (float) Math.PI) * 1.8F;
        rightArm.zRot = 0.05F + MathHelper.sin(age * 0.07F) * 0.04F;
        leftArm.zRot = -rightArm.zRot;
        rightWing.yRot = 0.5F + MathHelper.sin(age * 0.9F) * 0.35F;
        leftWing.yRot = -rightWing.yRot;
        tail.xRot = -0.35F + MathHelper.sin(age * 0.1F) * 0.12F;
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
