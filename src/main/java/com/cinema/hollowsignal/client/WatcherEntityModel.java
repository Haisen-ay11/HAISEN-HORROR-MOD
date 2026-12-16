package com.cinema.hollowsignal.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

public class WatcherEntityModel extends EntityModel<WatcherEntityRenderer.WatcherRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public WatcherEntityModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData body = root.addChild("body",
            ModelPartBuilder.create().uv(16, 16).cuboid(-4.0f, -18.0f, -2.0f, 8.0f, 18.0f, 4.0f),
            ModelTransform.of(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        body.addChild("head",
            ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -9.0f, -4.5f, 9.0f, 9.0f, 9.0f),
            ModelTransform.of(0.0f, -18.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        body.addChild("left_arm",
            ModelPartBuilder.create().uv(40, 16).cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 24.0f, 3.0f),
            ModelTransform.of(5.5f, -16.5f, 0.0f, 0.0f, 0.0f, 0.0f)
        );
        body.addChild("right_arm",
            ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 24.0f, 3.0f),
            ModelTransform.of(-5.5f, -16.5f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        root.addChild("left_leg",
            ModelPartBuilder.create().uv(0, 16).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 22.0f, 3.0f),
            ModelTransform.of(2.2f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );
        root.addChild("right_leg",
            ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 22.0f, 3.0f),
            ModelTransform.of(-2.2f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(WatcherEntityRenderer.WatcherRenderState state) {
        super.setAngles(state);
        float age = state.age;
        float limbAngle = state.limbSwingAnimationProgress;
        float limbDist = state.limbSwingAmplitude;

        this.head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        float breathe = MathHelper.sin(age * 0.08f) * 0.04f;
        this.body.pitch = 0.12f + breathe;

        switch (state.animState) {
            case 3 -> {
                float snapAngle = (MathHelper.sin(age * 0.15f) > 0.3f) ? 0.42f : -0.35f;
                float jitter = MathHelper.sin(age * 1.9f) * 0.06f;
                this.head.roll = snapAngle + jitter;
                this.body.pitch = 0.22f;
                this.leftArm.roll = -0.15f + jitter;
                this.rightArm.roll = 0.15f - jitter;
                this.leftLeg.pitch = 0.0f;
                this.rightLeg.pitch = 0.0f;
            }
            case 2 -> {
                this.body.pitch = 0.48f;
                this.head.pitch -= 0.35f;
                this.head.roll = MathHelper.sin(age * 0.7f) * 0.25f;
                this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.9f) * 1.3f * limbDist;
                this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.9f + MathHelper.PI) * 1.3f * limbDist;
                this.leftArm.pitch = -0.6f + MathHelper.cos(limbAngle * 0.9f + MathHelper.PI) * 1.1f * limbDist;
                this.rightArm.pitch = -0.6f + MathHelper.cos(limbAngle * 0.9f) * 1.1f * limbDist;
            }
            case 1 -> {
                this.head.roll = 0.18f + MathHelper.sin(age * 0.06f) * 0.08f;
                this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.85f * limbDist;
                this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + MathHelper.PI) * 0.85f * limbDist;
                this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f + MathHelper.PI) * 0.5f * limbDist;
                this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.5f * limbDist;
                this.leftArm.roll = -0.08f + breathe;
                this.rightArm.roll = 0.08f - breathe;
            }
            default -> {
                this.head.roll = MathHelper.sin(age * 0.04f) * 0.24f;
                this.leftArm.roll = -0.06f + breathe;
                this.rightArm.roll = 0.06f - breathe;
                this.leftLeg.pitch = 0.0f;
                this.rightLeg.pitch = 0.0f;
            }
        }
    }
}
