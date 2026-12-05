package com.example.securitycams.data;

import com.example.securitycams.ModBlocks;
import com.example.securitycams.SecurityCams;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Per-dimension registry of all placed cameras. Saved together with the world,
 * so cameras survive restarts.
 */
public class CameraData extends WorldSavedData {
    private static final String ID = SecurityCams.MODID + "_cameras";

    private final List<CameraInfo> cameras = new ArrayList<CameraInfo>();
    private int nextId = 1;

    public CameraData() {
        super(ID);
    }

    public CameraData(String name) {
        super(name);
    }

    public static CameraData get(World world) {
        MapStorage storage = world.getPerWorldStorage();
        CameraData data = (CameraData) storage.getOrLoadData(CameraData.class, ID);
        if (data == null) {
            data = new CameraData();
            storage.setData(ID, data);
        }
        return data;
    }

    public CameraInfo add(BlockPos pos) {
        for (CameraInfo c : cameras) {
            if (c.pos.equals(pos)) {
                return c;
            }
        }
        CameraInfo info = new CameraInfo(nextId++, pos);
        cameras.add(info);
        markDirty();
        return info;
    }

    public CameraInfo remove(BlockPos pos) {
        Iterator<CameraInfo> it = cameras.iterator();
        while (it.hasNext()) {
            CameraInfo c = it.next();
            if (c.pos.equals(pos)) {
                it.remove();
                markDirty();
                return c;
            }
        }
        return null;
    }

    public CameraInfo remove(int id) {
        Iterator<CameraInfo> it = cameras.iterator();
        while (it.hasNext()) {
            CameraInfo c = it.next();
            if (c.id == id) {
                it.remove();
                markDirty();
                return c;
            }
        }
        return null;
    }

    public CameraInfo find(int id) {
        for (CameraInfo c : cameras) {
            if (c.id == id) {
                return c;
            }
        }
        return null;
    }

    public List<CameraInfo> getAll() {
        return new ArrayList<CameraInfo>(cameras);
    }

    /** Drops registry entries whose block no longer exists (only checks loaded chunks). */
    public void validate(World world) {
        Iterator<CameraInfo> it = cameras.iterator();
        boolean changed = false;
        while (it.hasNext()) {
            CameraInfo c = it.next();
            if (world.isBlockLoaded(c.pos) && world.getBlockState(c.pos).getBlock() != ModBlocks.CAMERA) {
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        cameras.clear();
        nextId = Math.max(1, nbt.getInteger("next"));
        NBTTagList list = nbt.getTagList("cameras", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            cameras.add(new CameraInfo(t.getInteger("id"), new BlockPos(t.getInteger("x"), t.getInteger("y"), t.getInteger("z"))));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("next", nextId);
        NBTTagList list = new NBTTagList();
        for (CameraInfo c : cameras) {
            NBTTagCompound t = new NBTTagCompound();
            t.setInteger("id", c.id);
            t.setInteger("x", c.pos.getX());
            t.setInteger("y", c.pos.getY());
            t.setInteger("z", c.pos.getZ());
            list.appendTag(t);
        }
        nbt.setTag("cameras", list);
        return nbt;
    }
}
