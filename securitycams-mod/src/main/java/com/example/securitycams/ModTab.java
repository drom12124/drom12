package com.example.securitycams;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class ModTab extends CreativeTabs {
    public static final ModTab INSTANCE = new ModTab();

    private ModTab() {
        super("securitycams");
    }

    @Override
    public ItemStack getTabIconItem() {
        return new ItemStack(ModItems.TABLET);
    }
}
