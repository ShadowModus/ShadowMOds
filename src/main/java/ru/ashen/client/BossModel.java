package ru.ashen.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.ashen.entity.AbstractBoss;

public class BossModel<T extends AbstractBoss> extends EntityModel<T> {
    private static final int HEAD = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5, WEAPON = 6;

    private final ModelPart[] parts;
    private final int[] roles;

    public BossModel(int[][] spec) {
        textureWidth = 128;
        textureHeight = 256;
        parts = new ModelPart[spec.length];
        roles = new int[spec.length];
        for (int i = 0; i < spec.length; i++) {
            int[] s = spec[i];
            roles[i] = s[0];
            parts[i] = new ModelPart(this, s[1], s[2]);
            parts[i].setPivot(s[3], s[4], s[5]);
            parts[i].addCuboid(s[6], s[7], s[8], s[9], s[10], s[11]);
        }
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float swing = MathHelper.cos(limbAngle * 0.5f) * limbDistance;
        float right = -swing * 0.5f;
        float left = swing * 0.5f;
        float roll = 0;
        int pose = entity.getAttackPose();
        if (pose == AbstractBoss.POSE_RIGHT) {
            right = -2.6f;
            roll = 0.5f;
        } else if (pose == AbstractBoss.POSE_BOTH) {
            right = -3.0f;
            left = -3.0f;
        } else if (pose == AbstractBoss.POSE_LEAN) {
            right = 0.9f;
            left = 0.9f;
        }
        for (int i = 0; i < parts.length; i++) {
            ModelPart part = parts[i];
            if (roles[i] == HEAD) {
                part.yaw = headYaw * 0.017453292f;
                part.pitch = headPitch * 0.017453292f;
            } else if (roles[i] == ARM_R || roles[i] == WEAPON) {
                part.pitch = right;
                part.roll = roll;
            } else if (roles[i] == ARM_L) {
                part.pitch = left;
            } else if (roles[i] == LEG_R) {
                part.pitch = swing;
            } else if (roles[i] == LEG_L) {
                part.pitch = -swing;
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        for (ModelPart part : parts) part.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
