package dev.ken.applemod.entities.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ken.applemod.Main;
import dev.ken.applemod.entities.custom.RunoEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RunoRenderer extends MobRenderer<RunoEntity, RunoModel<RunoEntity>> {
    public RunoRenderer(EntityRendererProvider.Context context) {
        super(context, new RunoModel<>(context.bakeLayer(ModModelLayers.RUNO_LAYER)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(RunoEntity pEntity) {
        return ResourceLocation.fromNamespaceAndPath(Main.MODID, "textures/entity/runo.png");
    }

    @Override
    public void render(RunoEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);

    }

}
