import glob, os, json

# Находим реальную белую текстуру в textures/block
cands = [os.path.splitext(os.path.basename(f))[0] for f in glob.glob("src/main/resources/assets/fstop/textures/block/*white*.png")]
tex_name = "fstop:block/" + (cands[0] if cands else "aperture_hall_panel")

for fn in (
    "aperture_white_panel.json", "aperture_white_slab.json", "aperture_white_slab_top.json",
    "aperture_white_stairs.json", "aperture_white_stairs_inner.json", "aperture_white_stairs_outer.json"
):
    p = f"src/main/resources/assets/fstop/models/block/{fn}"
    if fn == "aperture_white_panel.json":
        d = {"parent": "minecraft:block/cube_all", "textures": {"all": tex_name}}
    else:
        d = json.load(open(p))
        for k in d["textures"]: d["textures"][k] = tex_name
    json.dump(d, open(p, "w"), indent=2)

bs_slab = json.load(open("src/main/resources/assets/fstop/blockstates/aperture_white_slab.json"))
bs_slab["variants"]["type=double"]["model"] = "fstop:block/aperture_white_panel"
json.dump(bs_slab, open("src/main/resources/assets/fstop/blockstates/aperture_white_slab.json", "w"), indent=2)

# Чистый рабочий ApertureCubeItem.java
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
    public ApertureCubeItem(Properties properties) { this(properties, 0); }
    public ApertureCubeItem(Properties properties, int cubeKind) { super(properties); this.cubeKind = cubeKind; }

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

# Раскраска Куба-компаньона и Ретро-куба
cr = "src/client/java/com/fstop/client/render/entity/ApertureCubeRenderer.java"
crs = open(cr, encoding="utf-8").read()
if "getCubeKind" not in crs:
    crs = crs.replace("float s = entity.getCubeScale();", "float s = entity.getCubeScale();\n        int kind = entity.getCubeKind();")
    crs = crs.replace("0.95f, 0.45f, 0.10f", "(kind == 1 ? 0.95f : (kind == 2 ? 0.85f : 0.95f)), (kind == 1 ? 0.42f : (kind == 2 ? 0.68f : 0.45f)), (kind == 1 ? 0.72f : (kind == 2 ? 0.22f : 0.10f))")
    crs = crs.replace("0.78f, 0.80f, 0.84f", "(kind == 2 ? 0.62f : 0.78f), (kind == 2 ? 0.42f : 0.80f), (kind == 2 ? 0.22f : 0.84f)")
    open(cr, "w", encoding="utf-8").write(crs)
