# Fly + Clip

A client-side Fabric mod for Minecraft **26.4.1**.

## Controls
- **F4** — toggle local Fly + Clip
- **WASD** — move horizontally
- **Space** — fly up
- **Left Shift** — fly down
- **Sprint** — move faster
- **F6** — request click teleport to the block you're looking at (requires the server companion and operator permission)

## Server permissions and anti-kick
A client-only mod cannot stop a server from correcting movement or kicking a player. F6 sends a normal `/flycliptp x y z` command. The server companion must register that command and check operator permissions before teleporting. No stealth or anti-cheat bypass is included.

## Build
Use Java 25 and run `gradle build` from `versions/26.4.1`. The JAR is written to `versions/26.4.1/build/libs/`.
