# PotionHUD

A potion effects HUD for Forge 1.8.9 with [OneConfig](https://polyfrost.org/projects/oneconfig). Small, and it does one thing.

```
[icon] Speed II        [icon] Speed II 2:00
       2:00            [icon] Strength 0:45
[icon] Strength        [icon] Regeneration II 0:07
       0:45
```

- Vanilla effect icons, name with level, time left.
- Two-line or one-line rows; icon on the left or right for either screen edge.
- Order by longest, shortest, name, or as applied.
- Warning below N seconds: the time turns red and the icon blinks.
- Name, time and warning colors; optionally the name in the effect's own color.
- Optional: hides the vanilla effect list beside the inventory and stops it
  shoving the inventory 60px to the right.
- Hidden when nothing is active, but always shown in the HUD editor so you can place it.

## Setup

Drop `PotionHUD-1.8.9-forge-<version>.jar` into `mods/`. OneConfig installs itself on first launch.
`/potionhud` or the OneConfig menu (right shift) for settings.

## Building

Needs JDK 17 to run Gradle and a JDK 8 (with `tools.jar`) for the Minecraft toolchain.

```sh
./gradlew build
# versions/1.8.9-forge/build/libs/PotionHUD-1.8.9-forge-<version>.jar
```

If Gradle picks up a Java 8 JRE instead of a JDK, point it at one in
`~/.gradle/gradle.properties`:

```properties
org.gradle.java.installations.paths=/path/to/jdk8
```

Built on Polyfrost's [OneConfig example mod](https://github.com/Polyfrost/OneConfigExampleMod).
