# Potted Farms (UNOFFICIAL)

Turn a corner of your workshop into a small tree farm. The plants stay in their pots while the harvest goes into a central hopper.

## Build a farm

1. Place a hopper above a chest, pointing into it.
2. Sneak and place an item frame flat on top of the hopper. Put a vanilla axe in the frame.
3. Point one to four neighboring hoppers into the center hopper.
4. Place a flower pot on each side hopper and plant a sapling, bamboo, cactus, a dead bush, azalea, mushroom or Nether fungus.

## Harvesting

Gold checks every 5 seconds at normal tick speed, netherite every 10, diamond every 15, iron every 20, stone every 25 and wood every 30. Checks use the world clock. The first harvest can come sooner.

Bamboo, cactus and dead bushes spare the axe. Mending prevents wear in this farm, Unbreaking reduces it and Silk Touch selects alternate drops. At one durability point the axe moves into the center hopper. If no slot is free, it stays in the frame until space opens up.

## Fabric 1.20.1

Install on the server or in your single-player instance with Java 17, Fabric Loader 0.16.14 or newer and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api). Avoid loading the original pack alongside this backport.

This Java implementation tracks loaded frames, skips wear when the hopper accepts nothing and supports 17 plants with 34 loot tables. Pale oak is unavailable in 1.20.1.

## Build

Use Gradle 8.14.3 with JDK 21 and run `gradle build`. Output targets Java 17.

## Credits

Based on [Pepsied's Potted Farms](https://www.curseforge.com/minecraft/mc-mods/pepsied-potted-farms) and its [1.1.0 loot tables](https://modrinth.com/project/chaqsI3O/version/qD3s0rx1) under MIT. [Backport source and issues](https://github.com/JustHari01/Potted-Farms-1.20.1-Fabric-Backport).

AI tools assisted with porting, testing, icon preparation and documentation.