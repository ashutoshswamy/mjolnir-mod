# Mjolnir

![Mjolnir Thunder Mod Banner](assets/banner.png)

A Minecraft Forge mod for **Minecraft 1.20.1** that adds a cinematic, ability-driven thunder hammer inspired by Mjolnir.

## Features

- Throwable hammer projectile with recall behavior
- Ability system with per-ability cooldown tracking
- Lightning strike targeting on looked-at blocks
- Ground slam with knockback and area damage
- Hammer propulsion flight burst
- Thunder Mode buff state with enhanced melee effects
- GeckoLib-powered custom item/entity models and animations
- Custom creative tab entry for quick testing

## Tech Stack

- Minecraft: `1.20.1`
- Forge: `47.4.0`
- GeckoLib: `4.7.4`
- Java: `17`
- Gradle + ForgeGradle `6.x`

## Controls

Default keybinds (configurable in Minecraft controls):

- `R` -> Lightning Strike
- `V` -> Ground Slam
- `F` -> Hammer Propulsion
- `G` -> Thunder Mode
- `X` -> Recall Hammer

Hammer right-click behavior:

- Normal right-click: throw hammer
- Sneak + right-click: ground slam
- Right-click while hammer is thrown: recall hammer

## Gameplay Notes

- Most abilities require holding Mjolnir in the main hand.
- Thunder Mode grants temporary combat buffs and can trigger bonus lightning effects.
- The hammer item is registered with durability (`2048`) and stack size (`1`).

## Crafting Recipe

Mjolnir is crafted with a shaped recipe:

![Mjolnir Crafting Recipe](assets/recipe.png)

```text
I N I
I S I
  S
```

- `I` = Netherite Ingot
- `N` = Nether Star
- `S` = Stick

## Getting Started (Development)

### Prerequisites

- Java 17
- Gradle 8+ (or use Gradle Wrapper if you add one)

### Build

```bash
./gradlew build
```

### Run Client (Dev)

```bash
./gradlew runClient
```

### Run Dedicated Server (Dev)

```bash
./gradlew runServer
```

## Project Structure

- `src/main/java/com/mjolnir/mjolnir/MjolnirMod.java` - mod bootstrap and registrations
- `src/main/java/com/mjolnir/mjolnir/item/` - Mjolnir item logic
- `src/main/java/com/mjolnir/mjolnir/ability/` - ability activation + cooldown management
- `src/main/java/com/mjolnir/mjolnir/entity/` - throwable projectile entity
- `src/main/java/com/mjolnir/mjolnir/network/` - C2S ability packets/network channel
- `src/main/java/com/mjolnir/mjolnir/client/` - keybinds, client events, render hooks
- `src/main/resources/assets/mjolnir/` - models, textures, animations, localization

## License

Current mod metadata declares **All Rights Reserved**.
