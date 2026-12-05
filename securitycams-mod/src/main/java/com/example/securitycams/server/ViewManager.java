package com.example.securitycams.server;

import com.example.securitycams.ModBlocks;
import com.example.securitycams.ModItems;
import com.example.securitycams.block.BlockCamera;
import com.example.securitycams.data.CameraData;
import com.example.securitycams.data.CameraInfo;
import com.example.securitycams.network.NetworkHandler;
import com.example.securitycams.network.PacketCameraList;
import com.example.securitycams.network.PacketViewState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server side of the "live view".
 * <p>
 * Watching a camera = the player is put into spectator mode at the camera lens
 * (so the real world around the camera is streamed to him in real time, at any
 * distance) and his original position / game mode are stored in his persistent
 * data. Leaving the view restores them.
 */
public final class ViewManager {
    private static final String TAG = "securitycams_origin";
    private static final Map<UUID, Integer> VIEWING = new HashMap<UUID, Integer>();

    private ViewManager() {
    }

    public static boolean isViewing(EntityPlayerMP player) {
        return VIEWING.containsKey(player.getUniqueID());
    }

    private static boolean holdsTablet(EntityPlayerMP p) {
        return p.getHeldItemMainhand().getItem() == ModItems.TABLET || p.getHeldItemOffhand().getItem() == ModItems.TABLET;
    }

    private static NBTTagCompound persisted(EntityPlayerMP p, boolean create) {
        NBTTagCompound root = p.getEntityData();
        if (!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            if (!create) {
                return null;
            }
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    /** Start watching camera camId, or switch to it if already watching. */
    public static void view(EntityPlayerMP p, int camId) {
        boolean viewing = isViewing(p);
        if (!viewing && !holdsTablet(p)) {
            return;
        }
        WorldServer world = p.getServerWorld();
        CameraData data = CameraData.get(world);
        CameraInfo info = data.find(camId);
        IBlockState state = info == null ? null : world.getBlockState(info.pos);
        if (info == null || state.getBlock() != ModBlocks.CAMERA) {
            if (info != null) {
                data.remove(camId);
            }
            fallback(p);
            return;
        }

        NBTTagCompound pers = persisted(p, true);
        if (!pers.hasKey(TAG, 10)) {
            NBTTagCompound o = new NBTTagCompound();
            o.setDouble("x", p.posX);
            o.setDouble("y", p.posY);
            o.setDouble("z", p.posZ);
            o.setFloat("yaw", p.rotationYaw);
            o.setFloat("pitch", p.rotationPitch);
            o.setInteger("gm", p.interactionManager.getGameType().getID());
            o.setInteger("dim", p.dimension);
            pers.setTag(TAG, o);
        }

        EnumFacing f = state.getValue(BlockCamera.FACING);
        double x = info.pos.getX() + 0.5D + f.getFrontOffsetX() * 0.3D;
        double z = info.pos.getZ() + 0.5D + f.getFrontOffsetZ() * 0.3D;
        double y = info.pos.getY() + 0.4D - p.getEyeHeight();

        if (p.interactionManager.getGameType() != GameType.SPECTATOR) {
            p.setGameType(GameType.SPECTATOR);
        }
        p.connection.setPlayerLocation(x, y, z, f.getHorizontalAngle(), 14.0F);
        world.getPlayerChunkMap().updateMovingPlayer(p);
        VIEWING.put(p.getUniqueID(), camId);
        NetworkHandler.sendTo(new PacketViewState(camId, data.getAll()), p);
    }

    /** Camera we wanted is gone: go to another one, or leave the view / refresh the list. */
    private static void fallback(EntityPlayerMP p) {
        CameraData data = CameraData.get(p.getServerWorld());
        List<CameraInfo> all = data.getAll();
        if (isViewing(p)) {
            if (all.isEmpty()) {
                stop(p, true);
            } else {
                view(p, all.get(0).id);
            }
        } else {
            NetworkHandler.sendTo(new PacketCameraList(all), p);
        }
    }

    /** Return the player to where he was before watching. */
    public static void stop(EntityPlayerMP p, boolean notify) {
        VIEWING.remove(p.getUniqueID());
        NBTTagCompound pers = persisted(p, false);
        if (pers != null && pers.hasKey(TAG, 10)) {
            NBTTagCompound o = pers.getCompoundTag(TAG);
            pers.removeTag(TAG);
            GameType gm = GameType.getByID(o.getInteger("gm"));
            if (p.interactionManager.getGameType() != gm) {
                p.setGameType(gm);
            }
            if (o.getInteger("dim") == p.dimension) {
                p.connection.setPlayerLocation(o.getDouble("x"), o.getDouble("y"), o.getDouble("z"), o.getFloat("yaw"), o.getFloat("pitch"));
                p.getServerWorld().getPlayerChunkMap().updateMovingPlayer(p);
            }
        }
        if (notify) {
            NetworkHandler.sendTo(new PacketViewState(-1, new ArrayList<CameraInfo>()), p);
        }
    }

    public static void restoreIfNeeded(EntityPlayerMP p) {
        NBTTagCompound pers = persisted(p, false);
        if (pers != null && pers.hasKey(TAG, 10)) {
            stop(p, false);
        }
    }

    /** Called when a camera block was destroyed: kick viewers of it to another camera. */
    public static void onCameraRemoved(final World world, int camId) {
        final MinecraftServer server = world.getMinecraftServer();
        if (server == null) {
            return;
        }
        final List<EntityPlayerMP> affected = new ArrayList<EntityPlayerMP>();
        for (Map.Entry<UUID, Integer> e : new ArrayList<Map.Entry<UUID, Integer>>(VIEWING.entrySet())) {
            if (e.getValue() == camId) {
                EntityPlayerMP p = server.getPlayerList().getPlayerByUUID(e.getKey());
                if (p != null && p.world == world) {
                    affected.add(p);
                }
            }
        }
        if (affected.isEmpty()) {
            return;
        }
        server.addScheduledTask(new Runnable() {
            @Override
            public void run() {
                for (EntityPlayerMP p : affected) {
                    fallback(p);
                }
            }
        });
    }
}
