package ru.beaverwildlife.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Java Edition adaptation of the supplied symmetrical Blockbench beaver. */
public final class BeaverModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart root, head, tail, armL, armR, legL, legR;
    public BeaverModel(ModelPart root) {
        super(root);
        this.root=root; this.head=root.getChild("head"); this.tail=root.getChild("tail");
        this.armL=root.getChild("arm_l"); this.armR=root.getChild("arm_r");
        this.legL=root.getChild("leg_l"); this.legR=root.getChild("leg_r");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.offset(0,18.5F,0));
        body.addOrReplaceChild("torso",CubeListBuilder.create().texOffs(0,0).addBox(-3.5F,-3.5F,-4.5F,7,6,9),PartPose.ZERO);
        body.addOrReplaceChild("belly",CubeListBuilder.create().texOffs(28,16).addBox(-2.5F,1.7F,-4,5,1,8),PartPose.ZERO);

        PartDefinition head=root.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.offset(0,17.6F,-4.2F));
        head.addOrReplaceChild("head_main",CubeListBuilder.create().texOffs(0,16).addBox(-3,-2.8F,-4.8F,6,5,5),PartPose.ZERO);
        head.addOrReplaceChild("cheeks",CubeListBuilder.create().texOffs(0,27).addBox(-3.05F,0.25F,-4.9F,6,2,3),PartPose.ZERO);
        head.addOrReplaceChild("snout",CubeListBuilder.create().texOffs(20,27).addBox(-2,0.1F,-6.3F,4,2,2),PartPose.ZERO);
        head.addOrReplaceChild("nose",CubeListBuilder.create().texOffs(34,27).addBox(-1,-0.2F,-6.5F,2,1,1),PartPose.ZERO);
        // Both eyes are attached to the head and mirrored across X=0.
        head.addOrReplaceChild("eye_l",CubeListBuilder.create().texOffs(42,27).addBox(-3.1F,-1.4F,-4,1,1,1),PartPose.ZERO);
        head.addOrReplaceChild("eye_r",CubeListBuilder.create().texOffs(47,27).addBox(2.1F,-1.4F,-4,1,1,1),PartPose.ZERO);
        head.addOrReplaceChild("ear_l",CubeListBuilder.create().texOffs(52,26).addBox(-3.4F,-3.6F,-1.4F,1,2,1),PartPose.ZERO);
        head.addOrReplaceChild("ear_r",CubeListBuilder.create().texOffs(57,26).addBox(2.4F,-3.6F,-1.4F,1,2,1),PartPose.ZERO);
        head.addOrReplaceChild("tooth_l",CubeListBuilder.create().texOffs(49,30).addBox(-1.05F,1.6F,-6.1F,1,2,0),PartPose.ZERO);
        head.addOrReplaceChild("tooth_r",CubeListBuilder.create().texOffs(54,30).addBox(0.05F,1.6F,-6.1F,1,2,0),PartPose.ZERO);

        PartDefinition tail=root.addOrReplaceChild("tail",CubeListBuilder.create(),PartPose.offsetAndRotation(0,19.8F,4.3F,-8.0F*Mth.DEG_TO_RAD,0,0));
        // Source Blockbench tail UV starts at (33, 0); (42, 0) sampled outside the paddle atlas.
        tail.addOrReplaceChild("tail_paddle",CubeListBuilder.create().texOffs(33,0).addBox(-2.5F,-0.3F,-0.1F,5,1,9),PartPose.ZERO);
        PartDefinition armL=root.addOrReplaceChild("arm_l",CubeListBuilder.create(),PartPose.offset(-2.6F,19.8F,-3.2F));
        armL.addOrReplaceChild("arm_l_mesh",CubeListBuilder.create().texOffs(0,34).addBox(-1.1F,-0.3F,-1,2,4,2),PartPose.ZERO);
        PartDefinition armR=root.addOrReplaceChild("arm_r",CubeListBuilder.create(),PartPose.offset(2.6F,19.8F,-3.2F));
        armR.addOrReplaceChild("arm_r_mesh",CubeListBuilder.create().texOffs(28,34).addBox(-0.9F,-0.3F,-1,2,4,2),PartPose.ZERO);
        PartDefinition legL=root.addOrReplaceChild("leg_l",CubeListBuilder.create(),PartPose.offset(-2.8F,19.5F,2.6F));
        legL.addOrReplaceChild("leg_l_mesh",CubeListBuilder.create().texOffs(10,34).addBox(-1.2F,-0.3F,-1.4F,2,4,3),PartPose.ZERO);
        legL.addOrReplaceChild("foot_l_mesh",CubeListBuilder.create().texOffs(0,42).addBox(-1.5F,3.5F,-3,3,1,4),PartPose.ZERO);
        PartDefinition legR=root.addOrReplaceChild("leg_r",CubeListBuilder.create(),PartPose.offset(2.8F,19.5F,2.6F));
        legR.addOrReplaceChild("leg_r_mesh",CubeListBuilder.create().texOffs(37,34).addBox(-0.8F,-0.3F,-1.4F,2,4,3),PartPose.ZERO);
        legR.addOrReplaceChild("foot_r_mesh",CubeListBuilder.create().texOffs(16,42).addBox(-1.5F,3.5F,-3,3,1,4),PartPose.ZERO);
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float scale=state.isBaby?0.48F:1.0F;
        root.xScale=scale; root.yScale=scale; root.zScale=scale;
        // Scale the baby around the ground plane (Y=24 model pixels), not around
        // the model origin; otherwise its feet are lifted off the terrain.
        root.y=(1.0F-scale)*24.0F;
        head.xRot=state.xRot*Mth.DEG_TO_RAD;
        head.yRot=state.yRot*Mth.DEG_TO_RAD;
        float swing=Mth.cos(state.walkAnimationPos*0.6662F)*state.walkAnimationSpeed;
        armL.xRot=swing*0.65F; legR.xRot=swing*0.8F;
        armR.xRot=-swing*0.65F; legL.xRot=-swing*0.8F;
        tail.xRot=0.12F+Mth.cos(state.walkAnimationPos*0.35F)*0.08F;
    }
}
