# HardcoreConfig

**A lightweight Paper 26.1.2 plugin that adds a hardcore Spectator death system with craftable Totem Fragments and Revive Totems.**

HardcoreConfig keeps the high-stakes tension of Hardcore survival while letting teammates rescue fallen friends using custom-crafted items—without any permanent bans or annoying debuffs.

---

## How It Works

* **Locked Spectator Mode on Death:** When a player dies, their exact death coordinates are saved and they are instantly placed into locked Spectator mode so they can watch their friends play until revived.
* **Safe Revive at Death Location:** When a living teammate uses a renamed **Revive Totem**, the dead player teleports straight back to their exact death spot in Survival mode with full health, full hunger, and **5 seconds of Resistance & Fire Resistance** spawn protection against leftover lava or mobs.
* **Vanilla Totem Protection:** Holding a **Revive Totem** will not accidentally trigger a vanilla Totem of Undying pop on lethal damage, ensuring your revive item is never wasted.
* **Death Counter:** Tracks every player's total deaths for bragging rights without imposing gameplay penalties.

---

## Custom Items & Crafting Recipes

All custom recipes automatically unlock in every player's green **Crafting Book** upon joining the server.

### 1. Totem Fragment
*An enchanted Gold Nugget pulsing with soul energy, used as the core ingredient to craft Revive Totems.*
* **Top Row:** `[Empty]` — **Emerald Block** — `[Empty]`
* **Middle Row:** **Gold Ingot** — **Gold Ingot** — **Gold Ingot**
* **Bottom Row:** `[Empty]` — **Gold Ingot** — `[Empty]`

### 2. Revive Totem
*Brings an online teammate back from Spectator mode at their death location.*
* **Top Row:** **Diamond** — **Gold Ingot** — **Diamond**
* **Middle Row:** **Gold Ingot** — **Totem Fragment** — **Gold Ingot**
* **Bottom Row:** **Diamond** — **Gold Ingot** — **Diamond**

---

## How to Revive a Teammate

1. Craft a **Totem Fragment**, then use it to craft a **Revive Totem**.
2. Rename the **Revive Totem** in an **Anvil** to your dead friend's **exact Minecraft username**.
3. **Right-click** while holding the renamed totem *(your friend must be online in Spectator mode)*.

---

## Commands & Permissions

* `/deaths [player]` — Displays your (or another player's) total death count. *(Available to all players)*
* `/resetrevives <player>` — Resets a player's death state and sets their death count back to `0`. Requires OP (`hardcoreconfig.admin`).
* `/resetallrevives` — Resets all players' death states and death counts server-wide. Requires OP (`hardcoreconfig.admin`).
