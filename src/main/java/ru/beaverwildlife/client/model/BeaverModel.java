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

/** Symmetrical, compact vanilla-style beaver. The head faces negative Z. */
public final class BeaverModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart tail;

    public BeaverModel(ModelPart root) {
        super(root);
        this.root = root;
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

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -6.0F, -8.0F, 10.0F, 8.0F, 17.0F, none),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 6.0F, 7.0F, none)
                        .texOffs(30, 26).addBox(-2.5F, -1.5F, -7.0F, 5.0F, 3.0F, 3.0F, none)
                        .texOffs(48, 26).addBox(-1.0F, -0.5F, -8.0F, 2.0F, 1.5F, 1.0F, none),
                PartPose.offset(0.0F, 12.0F, -7.0F));

        // Mirrored ears on top/sides.
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(2.7F, -3.0F, 0.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(-2.7F, -3.0F, 0.0F));

        // One eye on each lateral side of the head, mirrored across the centerline.
        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -0.5F, -0.25F, 1.0F, 1.0F, 0.5F, none),
                PartPose.offset(3.55F, -0.5F, -2.0F));
        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -0.5F, -0.25F, 1.0F, 1.0F, 0.5F, none),
                PartPose.offset(-3.55F, -0.5F, -2.0F));

        // Broad, flattened paddle tail extending behind the body.
        root.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-4.0F, -0.5F, 0.0F, 8.0F, 1.5F, 9.0F, none),
                PartPose.offset(0.0F, 17.0F, 8.0F));

        CubeListBuilder leg = CubeListBuilder.create()
                .texOffs(32, 34).addBox(-1.25F, 0.0F, -1.25F, 2.5F, 3.5F, 2.5F, none)
                .texOffs(44, 34).addBox(-1.5F, 3.0F, -1.75F, 3.0F, 0.75F, 3.5F, none);

        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.4F, 17.0F, -5.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(3.4F, 17.0F, -5.0F));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.4F, 17.0F, 5.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.4F, 17.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        // Reset scale every frame; babies remain recognizably the same animal.
        float size = state.isBaby ? 0.62F : 1.0F;
        root.xScale = size;
        root.yScale = size;
        root.zScale = size;

        head.xRot = state.xRot * ((float) Math.PI / 180.0F);
        head.yRot = state.yRot * ((float) Math.PI / 180.0F);

        float speed = state.walkAnimationSpeed;
        float position = state.walkAnimationPos;
        rightFrontLeg.xRot = Mth.cos(position * 0.6662F) * 0.9F * speed;
        leftHindLeg.xRot = rightFrontLeg.xRot;
        leftFrontLeg.xRot = Mth.cos(position * 0.6662F + (float) Math.PI) * 0.9F * speed;
        rightHindLeg.xRot = leftFrontLeg.xRot;
        tail.yRot = Mth.cos(position * 0.25F) * 0.10F;
    }
}
