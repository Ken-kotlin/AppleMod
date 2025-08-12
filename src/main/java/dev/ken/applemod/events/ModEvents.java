package dev.ken.applemod.events;

import dev.ken.applemod.Main;
import dev.ken.applemod.entities.ModEntities;
import dev.ken.applemod.entities.custom.RunoEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.swing.text.html.parser.Entity;

@Mod.EventBusSubscriber(modid = Main.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.RUNO.get(), RunoEntity.createAttributes().build());

    }
}
