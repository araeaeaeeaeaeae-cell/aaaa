# HostileTame (Minecraft 1.21.1 · Fabric)

Tame hostile mobs with their own drops as food. Once tamed, they behave like loyal wolves:
- Follow you across the world (and teleport back if they fall > 12 blocks behind)
- Right-click to cycle **Follow → Stay → Wander**
- Attack wild mobs that hurt you, target mobs you hit, and optionally defend nearby threats
- Feed their drop item while damaged to heal them with heart particles

## Option A: Build the .jar in the cloud (no Java install needed)
1. Upload this extracted folder to a GitHub repository.
2. Open the **Actions** tab on GitHub and let **Build Fabric JAR** run (about 60 seconds).
3. Download `hostiletame-1.0.0-mc1.21.1` from Artifacts — inside is the ready-to-play `.jar`.

## Option B: Build the .jar locally (requires JDK 21 + Gradle 8.10)
- macOS / Linux: run `bash build.sh`
- Windows: double-click `build.bat`
- Copy `build/libs/hostiletame-1.0.0.jar` (not `-sources.jar`) into `.minecraft/mods/` alongside Fabric API `0.104.0+1.21.1`.

## Commands
- `/hostiletame list` — lists your nearby tamed mobs, modes, and HP
- `/hostiletame recall` — teleports all following/wandering companions to you
- `/hostiletame mode <follow|stay|wander>` — updates all nearby companions at once

## Enabled Tameable Mobs (26)
- **Zombie** (`minecraft:zombie`) — Food: rotten_flesh · Chance: 35% · Heal: 6 HP · Max HP: 30
- **Husk** (`minecraft:husk`) — Food: rotten_flesh · Chance: 35% · Heal: 6 HP · Max HP: 32
- **Drowned** (`minecraft:drowned`) — Food: rotten_flesh, copper_ingot · Chance: 30% · Heal: 6 HP · Max HP: 30
- **Skeleton** (`minecraft:skeleton`) — Food: bone · Chance: 33% · Heal: 6 HP · Max HP: 28
- **Stray** (`minecraft:stray`) — Food: bone · Chance: 30% · Heal: 6 HP · Max HP: 28
- **Bogged** (`minecraft:bogged`) — Food: bone, brown_mushroom · Chance: 30% · Heal: 6 HP · Max HP: 24
- **Wither Skeleton** (`minecraft:wither_skeleton`) — Food: coal, bone · Chance: 22% · Heal: 8 HP · Max HP: 40
- **Creeper** (`minecraft:creeper`) — Food: gunpowder · Chance: 25% · Heal: 6 HP · Max HP: 26
- **Spider** (`minecraft:spider`) — Food: string, spider_eye · Chance: 38% · Heal: 5 HP · Max HP: 26
- **Cave Spider** (`minecraft:cave_spider`) — Food: spider_eye, string · Chance: 32% · Heal: 5 HP · Max HP: 22
- **Enderman** (`minecraft:enderman`) — Food: ender_pearl · Chance: 20% · Heal: 10 HP · Max HP: 50
- **Blaze** (`minecraft:blaze`) — Food: blaze_rod, blaze_powder · Chance: 22% · Heal: 8 HP · Max HP: 32
- **Breeze** (`minecraft:breeze`) — Food: breeze_rod · Chance: 25% · Heal: 8 HP · Max HP: 36
- **Witch** (`minecraft:witch`) — Food: glowstone_dust, redstone, glass_bottle · Chance: 25% · Heal: 6 HP · Max HP: 32
- **Slime** (`minecraft:slime`) — Food: slime_ball · Chance: 45% · Heal: 5 HP · Max HP: 24
- **Magma Cube** (`minecraft:magma_cube`) — Food: magma_cream · Chance: 35% · Heal: 6 HP · Max HP: 28
- **Phantom** (`minecraft:phantom`) — Food: phantom_membrane · Chance: 28% · Heal: 6 HP · Max HP: 26
- **Pillager** (`minecraft:pillager`) — Food: emerald · Chance: 30% · Heal: 6 HP · Max HP: 32
- **Vindicator** (`minecraft:vindicator`) — Food: emerald · Chance: 25% · Heal: 8 HP · Max HP: 36
- **Evoker** (`minecraft:evoker`) — Food: emerald, totem_of_undying · Chance: 15% · Heal: 10 HP · Max HP: 40
- **Piglin** (`minecraft:piglin`) — Food: gold_ingot, porkchop · Chance: 35% · Heal: 6 HP · Max HP: 28
- **Zombified Piglin** (`minecraft:zombified_piglin`) — Food: gold_nugget, rotten_flesh · Chance: 40% · Heal: 6 HP · Max HP: 32
- **Guardian** (`minecraft:guardian`) — Food: prismarine_shard, cod · Chance: 25% · Heal: 6 HP · Max HP: 36
- **Hoglin** (`minecraft:hoglin`) — Food: crimson_fungus · Chance: 25% · Heal: 8 HP · Max HP: 45
- **Ghast** (`minecraft:ghast`) — Food: ghast_tear · Chance: 20% · Heal: 8 HP · Max HP: 28
- **Shulker** (`minecraft:shulker`) — Food: shulker_shell · Chance: 22% · Heal: 8 HP · Max HP: 40
