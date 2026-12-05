#!/usr/bin/env python3
"""Generates the mod textures (pure python, no dependencies)."""
import zlib, struct, os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "securitycams", "textures")

def write_png(path, w, h, px):
    raw = b"".join(b"\x00" + bytes([c for p in row for c in p]) for row in px)
    def chunk(t, d):
        c = struct.pack(">I", len(d)) + t + d
        return c + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(data)

def c(h, a=255): return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)
def blank(col): return [[col for _ in range(16)] for _ in range(16)]
def rect(px, x0, y0, x1, y1, col):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[y][x] = col

# ---- block texture: 4 quadrants (body / base / lens / rim) ----
px = blank(c(0x000000))
rect(px, 0, 0, 7, 7, c(0xB9BFC8))
for i in range(8):
    px[0][i] = px[7][i] = px[i][0] = px[i][7] = c(0x8D949E)
rect(px, 1, 3, 6, 3, c(0xA3AAB4))
for (x, y) in ((1, 1), (6, 1), (1, 6), (6, 6)):
    px[y][x] = c(0x5C626B)
rect(px, 8, 0, 15, 7, c(0x3B4048))
for y in range(8):
    for x in range(8, 16):
        if (x + y) % 2 == 0:
            px[y][x] = c(0x353A41)
for i in range(8, 16):
    px[0][i] = px[7][i] = c(0x59606B)
for i in range(8):
    px[i][8] = px[i][15] = c(0x59606B)
rect(px, 0, 8, 7, 15, c(0x14181E))
cx, cy = 3.5, 11.5
for y in range(8, 16):
    for x in range(0, 8):
        d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if d <= 3.6:
            px[y][x] = c(0x2C4A7A) if d > 2.6 else (c(0x0A1424) if d > 1.3 else c(0x16335E))
px[10][2] = c(0xA8CBFF)
px[10][3] = c(0x5F8FD6)
rect(px, 8, 8, 15, 15, c(0x1A1D22))
px[12][12] = c(0xFF3030)
px[12][13] = c(0xB01C1C)
write_png(os.path.join(OUT, "blocks", "camera.png"), 16, 16, px)

# ---- item texture: tablet ----
px = blank((0, 0, 0, 0))
rect(px, 2, 1, 13, 14, c(0x20252C))
for i in range(2, 14):
    px[1][i] = px[14][i] = c(0x59606B)
for i in range(1, 15):
    px[i][2] = px[i][13] = c(0x59606B)
for y in range(2, 13):
    col = c(0x12335A) if y < 6 else (c(0x0F2A4A) if y < 9 else c(0x0B1F38))
    for x in range(3, 13):
        px[y][x] = col
rect(px, 5, 5, 9, 8, c(0xD7E6F7))
rect(px, 10, 6, 11, 7, c(0x8DB4E3))
rect(px, 6, 6, 8, 7, c(0x16335E))
px[3][11] = c(0xFF4040)
rect(px, 7, 13, 8, 13, c(0xA7B0BC))
write_png(os.path.join(OUT, "items", "tablet.png"), 16, 16, px)
print("textures generated")
