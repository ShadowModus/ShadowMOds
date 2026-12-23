package ru.ashen.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.ashen.entity.WardenEntity;

public class WardenModel extends EntityModel<WardenEntity> {
    private final ModelPart body, head, crown, armR, armL, legR, legL, blade;

    public WardenModel() {
        textureWidth = 128;
        textureHeight = 128;
        body = new ModelPart(this, 0, 0);
        body.setPivot(0f, -2f, 0f);
        body.addCuboid(-7f, 0f, -4f, 14, 14, 8);
        head = new ModelPart(this, 48, 0);
        head.setPivot(0f, -2f, 0f);
        head.addCuboid(-4f, -9f, -4f, 8, 9, 8);
        crown = new ModelPart(this, 84, 0);
        crown.setPivot(0f, -2f, 0f);
        crown.addCuboid(-5f, -11f, -5f, 10, 3, 10);
        armR = new ModelPart(this, 0, 24);
        armR.setPivot(-9.5f, 0f, 0f);
        armR.addCuboid(-2.5f, -2f, -2.5f, 5, 16, 5);
        armL = new ModelPart(this, 24, 24);
        armL.setPivot(9.5f, 0f, 0f);
        armL.addCuboid(-2.5f, -2f, -2.5f, 5, 16, 5);
        legR = new ModelPart(this, 48, 24);
        legR.setPivot(-3.5f, 12f, 0f);
        legR.addCuboid(-3f, 0f, -3f, 6, 12, 6);
        legL = new ModelPart(this, 76, 24);
        legL.setPivot(3.5f, 12f, 0f);
        legL.addCuboid(-3f, 0f, -3f, 6, 12, 6);
        blade = new ModelPart(this, 0, 48);
        blade.setPivot(-9.5f, 0f, 0f);
        blade.addCuboid(-1f, 11f, -12f, 2, 22, 5);
    }

    @Override
    public void setAngles(WardenEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292f;
        head.pitch = headPitch * 0.017453292f;
        crown.yaw = head.yaw;
        crown.pitch = head.pitch;
        float swing = MathHelper.cos(limbAngle * 0.5f) * limbDistance;
        legR.pitch = swing;
        legL.pitch = -swing;
        armR.pitch = -swing * 0.5f;
        armL.pitch = swing * 0.5f;
        armR.roll = 0;
        armL.roll = 0;
        body.pitch = 0;
        // позы замаха: по ним игрок узнаёт атаку
        if (entity.getAttack() == WardenEntity.CLEAVE) {
            armR.pitch = -2.6f;
            armR.roll = 0.5f;
        } else if (entity.getAttack() == WardenEntity.SLAM) {
            armR.pitch = -3.0f;
            armL.pitch = -3.0f;
        } else if (entity.getAttack() == WardenEntity.CHARGE) {
            armR.pitch = 0.9f;
            armL.pitch = 0.9f;
            body.pitch = 0.3f;
        }
        blade.pitch = armR.pitch;
        blade.roll = armR.roll;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        head.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        crown.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        armR.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        armL.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        legR.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        legL.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        blade.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
