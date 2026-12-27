package ru.beaverwildlife.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * Blocky vanilla-style beaver model.
 * The body is deliberately low and elongated, with a broad flat paddle tail.
 */
public final class BeaverModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart tail;

    public BeaverModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation none = CubeDeformation.NONE;

        // Long, rounded-looking torso and a lighter underside.
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -7.0F, -7.0F, 10.0F, 8.0F, 16.0F, none)
                        .texOffs(0, 25).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 3.0F, 12.0F, none),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 7.0F, 8.0F, none)
                        .texOffs(32, 25).addBox(-2.5F, -1.5F, -7.0F, 5.0F, 3.0F, 3.0F, none)
                        .texOffs(48, 25).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 1.5F, 1.5F, none),
                PartPose.offset(0.0F, 12.0F, -6.0F));

        // Small ears and dark eyes sit on the sides of the head.
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(3.0F, -3.5F, 0.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(-3.0F, -3.5F, 0.0F));
        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, none),
                PartPose.offset(3.5F, -0.5F, -3.0F));
        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, none),
                PartPose.offset(-3.5F, -0.5F, -3.0F));

        // A wide, thin paddle-shaped tail, the beaver's key silhouette.
        root.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 8.0F, none),
                PartPose.offset(0.0F, 17.0F, 8.0F));

        CubeListBuilder leg = CubeListBuilder.create()
                .texOffs(32, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, none)
                .texOffs(44, 32).addBox(-1.8F, 3.0F, -2.0F, 3.6F, 1.0F, 4.0F, none);

        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.5F, 17.0F, -5.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(3.5F, 17.0F, -5.0F));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.5F, 17.0F, 5.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.5F, 17.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        head.xRot = state.xRot * ((float) Math.PI / 180.0F);
        head.yRot = state.yRot * ((float) Math.PI / 180.0F);

        float speed = state.walkAnimationSpeed;
        float position = state.walkAnimationPos;
        rightFrontLeg.xRot = Mth.cos(position * 0.6662F) * 1.1F * speed;
        leftHindLeg.xRot = rightFrontLeg.xRot;
        leftFrontLeg.xRot = Mth.cos(position * 0.6662F + (float) Math.PI) * 1.1F * speed;
        rightHindLeg.xRot = leftFrontLeg.xRot;
        tail.yRot = Mth.cos(position * 0.35F) * 0.12F;
    }
}
