# Aperture F-Stop Optical Camera Mod (v1.0.0) — Minecraft 1.20.1 Fabric

A **Minecraft 1.20.1 (Fabric)** mod inspired by Valve's cancelled *Portal* prequel **F-Stop** (Aperture Science Innovators, 1970s), featuring optical capture & placement mechanics, test chamber puzzle elements, conveyors, multi-floor elevators, and retro Aperture architecture.

---

## Key Features

### 1. F-Stop Optical Camera & Devices (`F-Stop: Story & Devices`)
* **Capture & Real-Space Manifestation:** Photograph entities, storage cubes, mannequins, and blocks onto Aperture Photographic Film, resize captured objects (`0.5x – 2.5x`) via `Shift + Mouse Wheel`, and manifest them back into the world with automatic player facing.
* **Through-Glass Optical Raycast:** Camera optics pass cleanly through glass blocks and glass panes without capturing the glass itself.
* **Camera Upgrades & Display Pedestal:** Scale Calibration Module, 3 tiers of Telephoto Lenses (`10m / 20m / 30m`), Wide-Angle Matrix (`3x3x3`), and an interactive Pedestal with a 3D radius visualizer.
* **Aperture Science Multitool:** Link buttons, switches, sliding gates, emancipation fields, conveyors, elevator terminals, assistant androids, and portal door frames with a live 3D cable visor.

### 2. Test Chamber Puzzle Mechanics (`F-Stop: Puzzle Elements`)
* **3 Canonical Emancipation Fields (`2×3`):**
  * **Orange Field:** Wipes developed F-Stop photographs and clears captured objects.
  * **Red Physical Grid:** Vaporizes physical items and entities with a dramatic disintegration effect.
  * **Purple Combined Field:** Enforces both optical and physical restrictions simultaneously.
* **All 9 Core Puzzle Elements from F-Stop Lore:**
  1. **Air Vent (`prop_air_vent`)** — Continuous upward airflow up to 8 blocks.
  2. **Steam Geyser (`prop_geyser`)** — High-pressure vertical impulse every 3 seconds.
  3. **Mousetrap (`prop_mousetrap`)** — Aperture Faith Plate catapult launching entities forward and upward.
  4. **Monopole Magnet (`prop_monopole`)** — Coil electromagnet with switchable polarity (`N` Attract / `S` Repel).
  5. **Position Swapper (`prop_swap`)** — Photographing the device instantly swaps positions with the player.
  6. **Optical Reflector (`prop_reflect`)** — Photographing the device instantly teleports the player to its location.
  7. **Linked Dollhouse (`prop_building`)** — Scalable (`0.5x – 2.5x`) miniature house acting as a linked portal (`#0–#5`).
  8. **Linked Portal Door Frame (`prop_linked_portal_door`)** — Two-way linked doorway portal paired with the Multitool.
  9. **Assistant Android (`npc_android`)** — Activated while linked controls are powered; supports **3 modes via `Shift + Right-Click`** (press pedestal switches/levers, stand on floor buttons, or push cubes onto buttons/conveyors).
* **Conveyor System & 3 Cube Variants:** Horizontal Conveyor Belt, Inclined Conveyor Lift, Weighted Storage Cube, Weighted Companion Cube, and 1970s Retro Cube with physical player/android pushing.
* **Aperture Elevator & Auto-Portals:** Multi-floor elevator terminal with custom floor naming, 6.5-second ride sequence with shaft audio and Aperture chime melody, plus Blue & Orange `2×3` Auto-Portals.

### 3. 1970s Aperture Architecture (`F-Stop: Building Blocks`)
* Retro office walls, mosaic tile floors, steel catwalks, ventilation grates, laboratory & walnut desks, slabs, stairs, and elevator shaft blocks.
* Full **English (`en_us`)** and **Russian (`ru_ru`)** localization + Survival crafting recipes.

---

## Installation
1. Install **Minecraft 1.20.1** with **Fabric Loader** and **Fabric API**.
2. Drop `fstop-mod-1.0.0.jar` into your `.minecraft/mods` folder.
