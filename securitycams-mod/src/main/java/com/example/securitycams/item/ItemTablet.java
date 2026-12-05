package com.example.securitycams.item;

import com.example.securitycams.ModTab;
import com.example.securitycams.SecurityCams;
import com.example.securitycams.data.CameraData;
import com.example.securitycams.network.NetworkHandler;
import com.example.securitycams.network.PacketCameraList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemTablet extends Item {
    public ItemTablet() {
        setRegistryName(SecurityCams.MODID, "tablet");
        setUnlocalizedName(SecurityCams.MODID + ".tablet");
        setCreativeTab(ModTab.INSTANCE);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            CameraData data = CameraData.get(world);
            data.validate(world);
            NetworkHandler.sendTo(new PacketCameraList(data.getAll()), (EntityPlayerMP) player);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }
}
