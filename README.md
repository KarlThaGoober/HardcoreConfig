**A simple configurble hardcore feature handler.**

# HardcoreRevive

A lightweight Paper **26.1.2** plugin that adds a 3-revive hardcore spectator system with a craftable **Revive Totem**.

## How It Works
* **Locked Spectator Mode on Death:** When a player dies, their death coordinates are saved and they are instantly placed into locked Spectator mode so they can watch their friends play.
* **3-Revive Limit:** Each player can be revived up to **3 times**. Upon dying after using all 3 revives, they remain permanently in Spectator mode.
* **Revive at Death Location:** When a living teammate uses a renamed **Revive Totem**, the dead player teleports straight back to their exact death spot in Survival mode with full health and hunger.

## Crafting Recipe
Craft a **Revive Totem** in a Crafting Table using:
* **4 Diamonds** (corners)
* **4 Gold Ingots** (top, bottom, left, right)
* **1 Netherite Scrap** (center)

## How to Revive a Teammate
1. Craft a **Revive Totem**.
2. Rename the totem in an **Anvil** to your dead friend's **exact Minecraft username**.
3. **Right-click** while holding the renamed totem (your friend must be online in Spectator mode).

## Commands & Permissions
* `/resetrevives <player>` — Resets a player's death state and revive count (`0/3`). Requires OP (`hardcorerevive.admin`).
* `/resetallrevives` — Resets all players' death states and revive counts. Requires OP (`hardcorerevive.admin`).
