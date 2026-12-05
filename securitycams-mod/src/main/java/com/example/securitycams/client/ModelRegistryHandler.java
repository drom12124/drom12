package com.example.securitycams.client;

import com.example.securitycams.ModBlocks;
import com.example.securitycams.ModItems;
import com.example.securitycams.SecurityCams;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = SecurityCams.MODID, value = Side.CLIENT)
public class ModelRegistryHandler {

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        register(ModItems.TABLET);
        register(Item.getItemFromBlock(ModBlocks.CAMERA));
    }

    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
