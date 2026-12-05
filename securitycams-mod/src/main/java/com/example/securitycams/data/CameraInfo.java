package com.example.securitycams.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** Immutable description of one camera (unique id per dimension + position). */
public final class CameraInfo {
    public final int id;
    public final BlockPos pos;

    public CameraInfo(int id, BlockPos pos) {
        this.id = id;
        this.pos = pos.toImmutable();
    }

    public static void writeList(ByteBuf buf, List<CameraInfo> list) {
        buf.writeInt(list.size());
        for (CameraInfo c : list) {
            buf.writeInt(c.id);
            buf.writeLong(c.pos.toLong());
        }
    }

    public static List<CameraInfo> readList(ByteBuf buf) {
        int n = buf.readInt();
        List<CameraInfo> list = new ArrayList<CameraInfo>(n);
        for (int i = 0; i < n; i++) {
            int id = buf.readInt();
            BlockPos pos = BlockPos.fromLong(buf.readLong());
            list.add(new CameraInfo(id, pos));
        }
        return list;
    }
}
