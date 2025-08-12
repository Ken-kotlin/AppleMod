package dev.ken.applemod.events;

import dev.ken.applemod.Main;
import dev.ken.applemod.entities.ModEntities;
import dev.ken.applemod.entities.client.ModModelLayers;
import dev.ken.applemod.entities.client.RunoModel;
import dev.ken.applemod.entities.client.RunoRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Main.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.RUNO_LAYER, RunoModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // ★ エンティティのRenderer登録
        event.registerEntityRenderer(ModEntities.RUNO.get(), RunoRenderer::new);
    }
}
