import zlib, struct, json

# 1. Чиним PNG конвейера (16x64)
def make_png(path, px):
    h = len(px); w = len(px[0])
    raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in px)
    ch = lambda t, d: struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    open(path, "wb").write(b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + ch(b"IDAT", zlib.compress(raw)) + ch(b"IEND", b""))

def rect(g, x1, y1, x2, y2, c):
    for y in range(y1, y2):
        for x in range(x1, x2):
            g[y][x] = c

G=(158,166,176,255); D=(48,54,62,255); B=(24,28,34,255); O=(228,112,32,255)
conv = [[B for _ in range(16)] for _ in range(64)]
for fr in range(4):
    oy = fr * 16
    rect(conv, 0, oy, 16, oy + 16, D)
    rect(conv, 0, oy, 2, oy + 16, O); rect(conv, 14, oy, 16, oy + 16, O)
    for y in range(16):
        if (y + fr * 2) % 4 == 0: rect(conv, 3, oy + y, 13, oy + y + 1, G)
        if (y + fr * 2) % 8 == 0: rect(conv, 6, oy + y, 10, oy + y + 1, O)
make_png("src/main/resources/assets/fstop/textures/block/aperture_conveyor.png", conv)

# 2. Берем реальную текстуру белой панели из aperture_white_panel.json и ставим в белые плиты и ступеньки
wp_data = json.load(open("src/main/resources/assets/fstop/models/block/aperture_white_panel.json"))
real_white_tex = list(wp_data.get("textures", {}).values())[0]
for fn in (
    "aperture_white_slab.json", "aperture_white_slab_top.json",
    "aperture_white_stairs.json", "aperture_white_stairs_inner.json", "aperture_white_stairs_outer.json"
):
    p = f"src/main/resources/assets/fstop/models/block/{fn}"
    d = json.load(open(p))
    for k in d["textures"]: d["textures"][k] = real_white_tex
    json.dump(d, open(p, "w"), indent=2)
bs_slab = json.load(open("src/main/resources/assets/fstop/blockstates/aperture_white_slab.json"))
bs_slab["variants"]["type=double"]["model"] = "fstop:block/aperture_white_panel"
json.dump(bs_slab, open("src/main/resources/assets/fstop/blockstates/aperture_white_slab.json", "w"), indent=2)

# 3. Чистый рабочий ApertureCubeItem.java (спавнит все 3 вида кубов!)
cube_item_code = """package com.fstop.item;

import com.fstop.FStopMod;
import com.fstop.entity.ApertureCubeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ApertureCubeItem extends Item {
    private final int cubeKind;

    public ApertureCubeItem(Properties properties) {
        this(properties, 0);
    }

    public ApertureCubeItem(Properties properties, int cubeKind) {
        super(properties);
        this.cubeKind = cubeKind;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.isClientSide) {
            ApertureCubeEntity cube = FStopMod.APERTURE_CUBE_ENTITY.create(level);
            if (cube != null) {
                float yaw = context.getPlayer() != null ? context.getPlayer().getYRot() + 180.0f : 0.0f;
                cube.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0f);
                cube.setCubeKind(this.cubeKind);
                level.addFreshEntity(cube);
                if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, pos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
"""
open("src/main/java/com/fstop/item/ApertureCubeItem.java", "w", encoding="utf-8").write(cube_item_code)

# 4. Раскраска Куба-компаньона (розовый) и Ретро-куба (дерево/латунь) в ApertureCubeRenderer.java
cr = "src/client/java/com/fstop/client/render/entity/ApertureCubeRenderer.java"
crs = open(cr, encoding="utf-8").read()
if "getCubeKind" not in crs:
    crs = crs.replace(
        "float s = entity.getCubeScale();",
        "float s = entity.getCubeScale();\n        int kind = entity.getCubeKind();"
    )
    crs = crs.replace(
        "0.95f, 0.45f, 0.10f",
        "(kind == 1 ? 0.95f : (kind == 2 ? 0.85f : 0.95f)), (kind == 1 ? 0.42f : (kind == 2 ? 0.68f : 0.45f)), (kind == 1 ? 0.72f : (kind == 2 ? 0.22f : 0.10f))"
    )
    crs = crs.replace(
        "0.78f, 0.80f, 0.84f",
        "(kind == 2 ? 0.62f : 0.78f), (kind == 2 ? 0.42f : 0.80f), (kind == 2 ? 0.22f : 0.84f)"
    )
    open(cr, "w", encoding="utf-8").write(crs)
