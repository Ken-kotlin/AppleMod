package dev.ken.applemod.entities.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ken.applemod.Main;
import dev.ken.applemod.entities.animations.RunoModelAnimation;
import dev.ken.applemod.entities.custom.RunoEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.ai.goal.GoalSelector;

public class RunoModel<T extends RunoEntity> extends HierarchicalModel<T> {
	// モデルのレイヤー名（EntityRendererProvider.Contextでbakeする際に使う）
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(
					ResourceLocation.fromNamespaceAndPath(Main.MODID, "runo_model"),
					"main"
			);


	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart left_arm;
	private final ModelPart right_arm;
	private final ModelPart leg;
	private final ModelPart left_leg;
	private final ModelPart right_leg;


	private final AnimationState walkAnimation = new AnimationState();
	private final AnimationState attackAnimation = new AnimationState();

	public RunoModel(ModelPart root) {
		this.root = root.getChild("root");
		this.body = this.root.getChild("body");
		this.head = this.root.getChild("head");
		this.left_arm = this.root.getChild("left_arm");
		this.right_arm = this.root.getChild("right_arm");
		this.leg = this.root.getChild("leg");
		this.left_leg = this.leg.getChild("left_leg");
		this.right_leg = this.leg.getChild("right_leg");
	}

	// モデルの形状とテクスチャの定義
	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 25.0F, -1.0F));

		root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 15).addBox(-3.0F, -17.0F, -1.0F, 6, 9, 4, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		root.addOrReplaceChild("head", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.0F, -4.1667F, -3.6667F, 8, 7, 8, new CubeDeformation(0.0F))
						.texOffs(14, 28).addBox(4.0F, -1.1667F, -0.6667F, 1, 3, 1, new CubeDeformation(0.0F))
						.texOffs(32, 11).addBox(-5.0F, -1.1667F, -0.6667F, 1, 3, 1, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -19.8333F, 0.6667F));

		root.addOrReplaceChild("left_arm", CubeListBuilder.create()
						.texOffs(20, 27).addBox(-1.5F, -2.0F, -2.0F, 3, 8, 4, new CubeDeformation(0.0F)),
				PartPose.offset(4.5F, -15.0F, 1.0F));

		root.addOrReplaceChild("right_arm", CubeListBuilder.create()
						.texOffs(20, 15).addBox(-1.5F, -2.0F, -2.0F, 3, 8, 4, new CubeDeformation(0.0F)),
				PartPose.offset(-4.5F, -15.0F, 1.0F));

		PartDefinition leg = root.addOrReplaceChild("leg", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		leg.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(0, 28).addBox(-1.5F, 0.0F, -2.0F, 3, 7, 4, new CubeDeformation(0.0F)),
				PartPose.offset(1.5F, -8.0F, 1.0F));

		leg.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(32, 0).addBox(-1.5F, 0.0F, -2.0F, 3, 7, 4, new CubeDeformation(0.0F)),
				PartPose.offset(-1.5F, -8.0F, 1.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
							   int packedLight, int packedOverlay,
							   float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return root;
	}



	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
						  float ageInTicks, float netHeadYaw, float headPitch) {

		this.root.getAllParts().forEach(ModelPart::resetPose);


		this.animateWalk(RunoModelAnimation.walk, limbSwing,limbSwingAmount, 2f, 2.5f);

		// 頭向き
		this.headAnim(entity, netHeadYaw, headPitch, ageInTicks);

	}
	private void headAnim(RunoEntity entity, float pNetHeadYaw, float pHeadPitch, float ageInTicks) {
		pNetHeadYaw = Mth.clamp(pNetHeadYaw, -30.0F, 30.0F);
		pHeadPitch = Mth.clamp(pHeadPitch, -25.0F, 45.0F);

		this.head.yRot = pNetHeadYaw * ((float) Math.PI / 180F);
		this.head.xRot = pHeadPitch * ((float) Math.PI / 180F);

	}


}