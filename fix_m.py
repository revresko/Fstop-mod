import zlib, struct, json

def make_png(path, px):
    h = len(px); w = len(px)
    raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in px)
    ch = lambda t, d: struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    open(path, "wb").write(b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + ch(b"IDAT", zlib.compress(raw)) + ch(b"IEND", b""))

def rect(g, x1, y1, x2, y2, c):
    for y in range(y1, y2):
        for x in range(x1, x2):
            g[y][x] = c

W=(232,236,240,255); G=(162,170,180,255); D=(52,58,66,255); B=(26,30,36,255)
R=(218,42,42,255); R2=(248,95,85,255); O=(240,125,30,255); C=(75,185,245,255)
Y1=(182,152,58,255); Y2=(156,128,46,255); GL=(155,215,240,255)

# 1. Автоматическая дверь (верх и низ 16x16, складываются в круг Aperture по центру)
ad_top = [[W for _ in range(16)] for _ in range(16)]
rect(ad_top, 0, 0, 16, 16, G)
rect(ad_top, 1, 1, 15, 16, W)
rect(ad_top, 2, 2, 14, 16, D)
rect(ad_top, 7, 0, 9, 16, B)
# Верхняя дуга логотипа Aperture
rect(ad_top, 5, 12, 11, 16, O)
rect(ad_top, 6, 13, 10, 16, W)
make_png("src/main/resources/assets/fstop/textures/block/aperture_auto_door_top.png", ad_top)

ad_bot = [[W for _ in range(16)] for _ in range(16)]
rect(ad_bot, 0, 0, 16, 16, G)
rect(ad_bot, 1, 0, 15, 15, W)
rect(ad_bot, 2, 0, 14, 14, D)
rect(ad_bot, 7, 0, 9, 16, B)
# Нижняя дуга логотипа Aperture
rect(ad_bot, 5, 0, 11, 4, C)
rect(ad_bot, 6, 0, 10, 3, W)
make_png("src/main/resources/assets/fstop/textures/block/aperture_auto_door_bot.png", ad_bot)

# 2. Ручная офисная дверь (верх со стеклом, низ сплошной с металлической пластиной)
md_top = [[Y1 for _ in range(16)] for _ in range(16)]
rect(md_top, 0, 0, 16, 16, D)
rect(md_top, 1, 1, 15, 16, Y1)
rect(md_top, 3, 2, 13, 10, G)
rect(md_top, 4, 3, 12, 9, GL)
rect(md_top, 5, 4, 7, 6, W)
make_png("src/main/resources/assets/fstop/textures/block/aperture_manual_door_top.png", md_top)

md_bot = [[Y1 for _ in range(16)] for _ in range(16)]
rect(md_bot, 0, 0, 16, 16, D)
rect(md_bot, 1, 0, 15, 15, Y1)
rect(md_bot, 2, 1, 14, 11, Y2)
rect(md_bot, 3, 2, 13, 10, Y1)
# Металлическая отбойная пластина у пола
rect(md_bot, 1, 12, 15, 15, G)
make_png("src/main/resources/assets/fstop/textures/block/aperture_manual_door_bot.png", md_bot)

# 3. Улучшенная текстура Напольной кнопки
fb = [[D for _ in range(16)] for _ in range(16)]
rect(fb, 0, 0, 16, 8, R)
rect(fb, 3, 2, 13, 6, R2)
rect(fb, 6, 3, 10, 5, W)
rect(fb, 0, 8, 16, 16, G)
rect(fb, 1, 9, 15, 15, D)
rect(fb, 2, 11, 14, 13, O)
make_png("src/main/resources/assets/fstop/textures/block/aperture_floor_button.png", fb)

# 4. Улучшенная текстура Пьедестальной кнопки
pb = [[W for _ in range(16)] for _ in range(16)]
rect(pb, 0, 0, 16, 8, W)
rect(pb, 2, 1, 14, 7, D)
rect(pb, 5, 2, 11, 6, C)
rect(pb, 0, 8, 16, 16, R)
rect(pb, 2, 9, 14, 14, R2)
make_png("src/main/resources/assets/fstop/textures/block/aperture_button.png", pb)

def faces(uv, tex):
    return {s: dict(uv=uv, texture=tex) for s in ("north", "south", "east", "west", "up", "down")}

uv16 = list((0, 0, 16, 16))
uv_edge = list((0, 0, 2, 16))
uv_handle = list((12, 12, 15, 15))

# === 3D МОДЕЛИ АВТОМАТИЧЕСКОЙ ДВЕРИ (Рама + 2 раздвижные створки) ===
for half, tex in (("lower", "fstop:block/aperture_auto_door_bot"), ("upper", "fstop:block/aperture_auto_door_top")):
    # Боковые стойки рамы двери (остаются всегда)
    frame_l = dict(name="frame_left", faces=faces(uv_edge, "#tex"))
    frame_l["from"] = list((0, 0, 5)); frame_l["to"] = list((1.5, 16, 11))
    frame_r = dict(name="frame_right", faces=faces(uv_edge, "#tex"))
    frame_r["from"] = list((14.5, 0, 5)); frame_r["to"] = list((16, 16, 11))

    # Закрытые створки (смыкаются в центре)
    leaf_cl_l = dict(name="leaf_l", faces=faces(list((0, 0, 8, 16)), "#tex"))
    leaf_cl_l["from"] = list((1.5, 0, 6.5)); leaf_cl_l["to"] = list((8, 16, 9.5))
    leaf_cl_r = dict(name="leaf_r", faces=faces(list((8, 0, 16, 16)), "#tex"))
    leaf_cl_r["from"] = list((8, 0, 6.5)); leaf_cl_r["to"] = list((14.5, 16, 9.5))

    m_closed = dict(parent="minecraft:block/block", textures=dict(tex=tex, particle=tex), elements=list((frame_l, frame_r, leaf_cl_l, leaf_cl_r)))
    with open(f"src/main/resources/assets/fstop/models/block/aperture_auto_door_{half}_closed.json", "w") as f:
        json.dump(m_closed, f)

    # Открытые створки (уезжают внутрь боковых стоек рамы, освобождая проход 13 пикселей!)
    leaf_op_l = dict(name="leaf_open_l", faces=faces(list((6, 0, 8, 16)), "#tex"))
    leaf_op_l["from"] = list((1.5, 0, 6.5)); leaf_op_l["to"] = list((3.0, 16, 9.5))
    leaf_op_r = dict(name="leaf_open_r", faces=faces(list((8, 0, 10, 16)), "#tex"))
    leaf_op_r["from"] = list((13.0, 0, 6.5)); leaf_op_r["to"] = list((14.5, 16, 9.5))

    m_open = dict(parent="minecraft:block/block", textures=dict(tex=tex, particle=tex), elements=list((frame_l, frame_r, leaf_op_l, leaf_op_r)))
    with open(f"src/main/resources/assets/fstop/models/block/aperture_auto_door_{half}_open.json", "w") as f:
        json.dump(m_open, f)

# === 3D МОДЕЛИ РУЧНОЙ ДВЕРИ (С объёмными ручками и распахиванием на 90°!) ===
for half, tex in (("lower", "fstop:block/aperture_manual_door_bot"), ("upper", "fstop:block/aperture_manual_door_top")):
    # Закрытая дверь (полотно вдоль X: 0..16, толщина Z: 6.5..9.5)
    door_cl = dict(name="door_leaf", faces=faces(uv16, "#tex"))
    door_cl["from"] = list((0, 0, 6.5)); door_cl["to"] = list((16, 16, 9.5))
    elems_cl = [door_cl]
    if half == "lower":
        # Объёмные металлические ручки с обеих сторон (на высоте 13..15)
        h_front = dict(name="handle_front", faces=faces(uv_handle, "#tex"))
        h_front["from"] = list((12, 13, 5.0)); h_front["to"] = list((14.5, 14.5, 6.5))
        h_back = dict(name="handle_back", faces=faces(uv_handle, "#tex"))
        h_back["from"] = list((12, 13, 9.5)); h_back["to"] = list((14.5, 14.5, 11.0))
        elems_cl.extend([h_front, h_back])

    with open(f"src/main/resources/assets/fstop/models/block/aperture_manual_door_{half}_closed.json", "w") as f:
        json.dump(dict(parent="minecraft:block/block", textures=dict(tex=tex, particle=tex), elements=elems_cl), f)

    # Открытая дверь (распахнута на 90° на петлях у левого края X: 0..3, Z: 0..16!)
    door_op = dict(name="door_leaf_open", faces=faces(uv16, "#tex"))
    door_op["from"] = list((0, 0, 0)); door_op["to"] = list((3, 16, 16))
    elems_op = [door_op]
    if half == "lower":
        h_op_l = dict(name="handle_open_l", faces=faces(uv_handle, "#tex"))
        h_op_l["from"] = list((-1.5, 13, 12)); h_op_l["to"] = list((0, 14.5, 14.5))
        h_op_r = dict(name="handle_open_r", faces=faces(uv_handle, "#tex"))
        h_op_r["from"] = list((3, 13, 12)); h_op_r["to"] = list((4.5, 14.5, 14.5))
        elems_op.extend([h_op_l, h_op_r])

    with open(f"src/main/resources/assets/fstop/models/block/aperture_manual_door_{half}_open.json", "w") as f:
        json.dump(dict(parent="minecraft:block/block", textures=dict(tex=tex, particle=tex), elements=elems_op), f)

for door_name in ("aperture_auto_door", "aperture_manual_door"):
    variants = dict()
    for facing, yrot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for half in ("lower", "upper"):
            variants[f"facing={facing},half={half},open=false"] = dict(model=f"fstop:block/{door_name}_{half}_closed", y=yrot)
            variants[f"facing={facing},half={half},open=true"] = dict(model=f"fstop:block/{door_name}_{half}_open", y=yrot)
    with open(f"src/main/resources/assets/fstop/blockstates/{door_name}.json", "w") as f:
        json.dump(dict(variants=variants), f)
    with open(f"src/main/resources/assets/fstop/models/item/{door_name}.json", "w") as f:
        json.dump({"parent": f"fstop:block/{door_name}_upper_closed"}, f)

# === 3D МОДЕЛЬ НАПОЛЬНОЙ КНОПКИ (Многоступенчатый восьмигранный подиум + круглая платформа) ===
for pressed, top_y in ((False, 7.5), (True, 3.0)):
    f1 = dict(name="base_wide", faces=faces(list((0, 8, 16, 16)), "#tex"))
    f1["from"] = list((0, 0, 2)); f1["to"] = list((16, 1.5, 14))
    f2 = dict(name="base_long", faces=faces(list((0, 8, 16, 16)), "#tex"))
    f2["from"] = list((2, 0, 0)); f2["to"] = list((14, 1.5, 16))
    f3 = dict(name="rim", faces=faces(list((0, 8, 16, 16)), "#tex"))
    f3["from"] = list((2, 1.5, 2)); f3["to"] = list((14, 2.5, 14))
    # Круглая (крестообразно-восьмигранная) красная платформа
    p1 = dict(name="pad_a", faces=faces(list((0, 0, 16, 8)), "#tex"))
    p1["from"] = list((3, 2.5, 4.5)); p1["to"] = list((13, top_y, 11.5))
    p2 = dict(name="pad_b", faces=faces(list((0, 0, 16, 8)), "#tex"))
    p2["from"] = list((4.5, 2.5, 3)); p2["to"] = list((11.5, top_y, 13))
    suf = "_on" if pressed else ""
    with open(f"src/main/resources/assets/fstop/models/block/aperture_floor_button{suf}.json", "w") as f:
        json.dump(dict(parent="minecraft:block/block", textures=dict(tex="fstop:block/aperture_floor_button", particle="fstop:block/aperture_floor_button"), elements=list((f1, f2, f3, p1, p2))), f)

# === 3D МОДЕЛЬ ПЬЕДЕСТАЛЬНОЙ КНОПКИ (В стиле Portal 2: тонкая стойка + капсула + кнопка) ===
for powered, btn_h in ((False, 16), (True, 14.8)):
    s1 = dict(name="base", faces=faces(list((0, 0, 16, 8)), "#tex"))
    s1["from"] = list((4, 0, 4)); s1["to"] = list((12, 1.5, 12))
    s2 = dict(name="neck", faces=faces(list((0, 0, 16, 8)), "#tex"))
    s2["from"] = list((6.5, 1.5, 6.5)); s2["to"] = list((9.5, 11.5, 9.5))
    s3 = dict(name="head", faces=faces(list((0, 0, 16, 8)), "#tex"))
    s3["from"] = list((4.5, 11.5, 4.5)); s3["to"] = list((11.5, 14.0, 11.5))
    s4 = dict(name="cap_a", faces=faces(list((0, 8, 16, 16)), "#tex"))
    s4["from"] = list((5.5, 14.0, 6.0)); s4["to"] = list((10.5, btn_h, 10.0))
s5 = dict(name="cap_b", faces=faces(list((0, 8, 16, 16)), "#tex"))
    suf = "_on" if powered else ""
    out = dict(parent="minecraft:block/block", textures=dict(tex="fstop:block/aperture_button", particle="fstop:block/aperture_button"), elements=list((s1, s2, s3, s4, s5)))
    with open(f"src/main/resources/assets/fstop/models/block/aperture_button{suf}.json", "w") as f:
        json.dump(out, f)
