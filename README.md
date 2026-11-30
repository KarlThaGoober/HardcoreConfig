# HardcoreConfig

**A configurable hardcore survival and 4-Tier Soul System plugin for Paper 26.1.2.**

HardcoreConfig replaces traditional permanent death bans with a progressive **Soul Tier** curse system, locked Spectator mode on death, and custom craftable items to revive teammates and purify your soul.

---

## How It Works

* **Locked Spectator Mode on Death:** When a player dies, their exact death coordinates are saved and they are instantly placed into locked Spectator mode so they can watch their friends play until revived.
* **Safe Revive at Death Location:** When a living teammate uses a renamed **Revive Totem**, the dead player teleports straight back to their exact death spot in Survival mode with full health, full hunger, and **5 seconds of Resistance & Fire Resistance** spawn protection.
* **Tab-List Tier Indicators:** Every player's name in the Tab list is automatically colored to reflect their current **Soul Tier**.

---

## The 4-Tier Soul System

Every death pushes your soul down through four tiers. Curses cannot be cleared by drinking milk buckets.

| Soul Tier | Total Deaths | Active Effects | Tab Color |
| :--- | :---: | :--- | :--- |
| **Green Tier** | `0` | Permanent **Haste I** *(particle-free)* | Green |
| **Yellow Tier** | `1–2` | *None* (Standard Survival) | Yellow |
| **Red Tier** | `3–4` | Permanent **Weakness I** | Red |
| **Postmortal Tier** | `5+` | Permanent **Weakness I** + **Mining Fatigue I** while below **Y = -25** | Dark Red |

---

## Custom Items & Crafting Recipes

All custom recipes automatically unlock in every player's green **Crafting Book** upon joining the server.

### 1. Totem Fragment
*An enchanted shard pulsing with soul energy, used as the core ingredient for Revive Totems and Soul Cleansers.*
* **Top Row:** `[Empty]` — **Emerald Block** — `[Empty]`
* **Middle Row:** **Gold Ingot** — **Gold Ingot** — **Gold Ingot**
* **Bottom Row:** `[Empty]` — **Gold Ingot** — `[Empty]`

### 2. Revive Totem
*Brings an online teammate back from Spectator mode at their death location.*
* **Top Row:** **Diamond** — **Gold Ingot** — **Diamond**
* **Middle Row:** **Gold Ingot** — **Totem Fragment** — **Gold Ingot**
* **Bottom Row:** **Diamond** — **Gold Ingot** — **Diamond**

### 3. Soul Cleanser
*An enchanted Wither Rose that purifies your soul and ascends you **1 Soul Tier** (`Postmortal → Red → Yellow → Green`).*
* **Top Row:** **Emerald Block** — **Emerald Block** — **Emerald Block**
* **Middle Row:** **Gold Ingot** — **Totem Fragment** — **Gold Ingot**
* **Bottom Row:** **Emerald Block** — **Emerald Block** — **Emerald Block**

---

## How to Use the Items

### Reviving a Teammate
1. Craft a **Revive Totem**.
2. Rename the totem in an **Anvil** to your dead friend's **exact Minecraft username**.
3. **Right-click** while holding the renamed totem *(your friend must be online in Spectator mode)*.

### Cleansing Your Soul
1. Craft a **Soul Cleanser**.
2. **Right-click** while holding it to step up **1 Soul Tier** *(cannot be planted on blocks)*.

---

## Commands & Permissions

* `/tier [player]` — Displays your (or another player's) current **Soul Tier** and total death count. *(Available to all players)*
* `/resetrevives <player>` — Resets a player's death state and restores them to **Green Tier** (`0` deaths). Requires OP (`hardcoreconfig.admin`).
* `/resetallrevives` — Resets all players' death states and **Soul Tiers** server-wide. Requires OP (`hardcoreconfig.admin`).
