import json

# 1. Обновляем FStopMod.java (APERTURE_AUTO_DOOR -> ApertureGateBlock)
p = "src/main/java/com/fstop/FStopMod.java"
s = open(p, encoding="utf-8").read()
s = s.replace("import com.fstop.block.ApertureDoorBlock;", "import com.fstop.block.ApertureDoorBlock;\nimport com.fstop.block.ApertureGateBlock;")
s = s.replace("new ApertureDoorBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().sound(SoundType.METAL), true)", "new ApertureGateBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().sound(SoundType.METAL))")
open(p, "w", encoding="utf-8").write(s)

# 2. Обновляем FStopClient.java (поддержка ApertureGateBlock в слое cutout для прозрачной арки)
cp = "src/client/java/com/fstop/client/FStopClient.java"
cs = open(cp, encoding="utf-8").read()
if "APERTURE_AUTO_DOOR" not in cs:
    cs = cs.replace("BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_PEDESTAL, RenderType.translucent());",
                    "BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_PEDESTAL, RenderType.translucent());\n        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_AUTO_DOOR, RenderType.cutout());")
    open(cp, "w", encoding="utf-8").write(cs)

# 3. Обновляем ApertureWrenchItem.java (Мультитул подключает кнопки к шлюзу 2x2 и переключает его начальное состояние)
wp = "src/main/java/com/fstop/item/ApertureWrenchItem.java"
ws = open(wp, encoding="utf-8").read()
ws = ws.replace("import com.fstop.block.ApertureDoorBlock;", "import com.fstop.block.ApertureDoorBlock;\nimport com.fstop.block.ApertureGateBlock;")
ws = ws.replace(
    "if (block instanceof ApertureDoorBlock door) {",
"if (block instanceof ApertureGateBlock gate) {\n                if (!level.isClientSide) {\n                    BlockPos base = ApertureGateBlock.getBasePos(pos, state);\n                    if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be) {\n                        be.toggleDefaultState();\n                        boolean inv = be.isDefaultOpenOrInverted();\n                        player.displayClientMessage(Component.literal(inv ? "§e[Мультитул] Шлюз 2x2: начально ОТКРЫТ" : "§b[Мультитул] Шлюз 2x2: начально ЗАКРЫТ"), true);\n                        level.playSound(null, base, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.4f);\n                    }\n                }\n                return InteractionResult.SUCCESS;\n            }\n            if (block instanceof ApertureDoorBlock door) {"
)
ws = ws.replace(
"if (isButton(block) || block instanceof ApertureDoorBlock || block instanceof AperturePortalBlock) {",
"if (isButton(block) || block instanceof ApertureDoorBlock || block instanceof ApertureGateBlock || block instanceof AperturePortalBlock) {"
)
ws = ws.replace(
"if (block instanceof ApertureDoorBlock door) targetPos = door.getBaseDoorPos(level, pos);",
"if (block instanceof ApertureDoorBlock door) targetPos = door.getBaseDoorPos(level, pos);\n            if (block instanceof ApertureGateBlock) targetPos = ApertureGateBlock.getBasePos(pos, state);"
)
ws = ws.replace(
"if (isButton(firstBlock) && block instanceof ApertureDoorBlock d2 && d2.isAutomaticDoor()) {",
"if (isButton(firstBlock) && (block instanceof ApertureGateBlock || (block instanceof ApertureDoorBlock d2 && d2.isAutomaticDoor()))) {"
)
ws = ws.replace(
"} else if (isButton(block) && firstBlock instanceof ApertureDoorBlock d1 && d1.isAutomaticDoor()) {",
"} else if (isButton(block) && (firstBlock instanceof ApertureGateBlock || (firstBlock instanceof ApertureDoorBlock d1 && d1.isAutomaticDoor()))) {"
)
open(wp, "w", encoding="utf-8").write(ws)

4. Локализация 0.9.5

lp = "src/main/resources/assets/fstop/lang/ru_ru.json"
ld = json.load(open(lp, encoding="utf-8"))
ld["block.fstop.aperture_auto_door"] = "Раздвижной шлюз Aperture (2x2)"
json.dump(ld, open(lp, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
