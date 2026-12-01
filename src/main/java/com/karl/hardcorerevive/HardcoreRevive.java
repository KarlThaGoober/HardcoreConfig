package com.karl.hardcorerevive;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class HardcoreRevive extends JavaPlugin implements Listener {

    private NamespacedKey fragmentKey;
    private NamespacedKey totemKey;
    private NamespacedKey cleanserKey;
    private File dataFile;
    private FileConfiguration dataConfig;

    @Override
    public void onEnable() {
        fragmentKey = new NamespacedKey(this, "totem_fragment");
        totemKey = new NamespacedKey(this, "revive_totem");
        cleanserKey = new NamespacedKey(this, "soul_cleanser");

        loadData();
        registerRecipes();
        getServer().getPluginManager().registerEvents(this, this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                applyTierEffects(player);
            }
        }, 20L, 40L);

        getLogger().info("HardcoreConfig v1.1.0 enabled!");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    private void loadData() {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        dataFile = new File(getDataFolder(), "players.yml");
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void saveData() {
        try { dataConfig.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }

    private ItemStack createTotemFragment() {
        ItemStack fragment = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta meta = fragment.getItemMeta();
        meta.displayName(Component.text("Totem Fragment", NamedTextColor.YELLOW, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("A core shard pulsing with soul energy.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Used to craft Revive Totems & Soul Cleansers.", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(fragmentKey, PersistentDataType.BYTE, (byte) 1);
        fragment.setItemMeta(meta);
        return fragment;
    }

    private ItemStack createReviveTotem() {
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta meta = totem.getItemMeta();
        meta.displayName(Component.text("Revive Totem", NamedTextColor.GOLD, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Rename this item to a dead player's name", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("in an Anvil, then right-click to revive them!", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(totemKey, PersistentDataType.BYTE, (byte) 1);
        totem.setItemMeta(meta);
        return totem;
    }

    private ItemStack createSoulCleanser() {
        ItemStack cleanser = new ItemStack(Material.WITHER_ROSE);
        ItemMeta meta = cleanser.getItemMeta();
        meta.displayName(Component.text("Soul Cleanser", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Right-click to purify your soul", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("and ascend 1 Soul Tier!", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(cleanserKey, PersistentDataType.BYTE, (byte) 1);
        cleanser.setItemMeta(meta);
        return cleanser;
    }

    private void registerRecipes() {
        ShapedRecipe fragmentRecipe = new ShapedRecipe(fragmentKey, createTotemFragment());
        fragmentRecipe.shape(" E ", "GGG", " G ");
        fragmentRecipe.setIngredient('E', Material.EMERALD_BLOCK);
        fragmentRecipe.setIngredient('G', Material.GOLD_INGOT);
        Bukkit.addRecipe(fragmentRecipe);

        ShapedRecipe totemRecipe = new ShapedRecipe(totemKey, createReviveTotem());
        totemRecipe.shape("DGD", "GFG", "DGD");
        totemRecipe.setIngredient('D', Material.DIAMOND);
        totemRecipe.setIngredient('G', Material.GOLD_INGOT);
        totemRecipe.setIngredient('F', new RecipeChoice.ExactChoice(createTotemFragment()));
        Bukkit.addRecipe(totemRecipe);

        ShapedRecipe cleanserRecipe = new ShapedRecipe(cleanserKey, createSoulCleanser());
        cleanserRecipe.shape("EEE", "GFG", "EEE");
        cleanserRecipe.setIngredient('E', Material.EMERALD_BLOCK);
        cleanserRecipe.setIngredient('G', Material.GOLD_INGOT);
        cleanserRecipe.setIngredient('F', new RecipeChoice.ExactChoice(createTotemFragment()));
        Bukkit.addRecipe(cleanserRecipe);
    }

    private int getDeaths(UUID uuid) {
        return dataConfig.getInt("players." + uuid + ".deaths", 0);
    }

    private String getTierName(int deaths) {
        if (deaths <= 0) return "Green Tier";
        if (deaths <= 2) return "Yellow Tier";
        if (deaths <= 4) return "Red Tier";
        return "Postmortal Tier";
    }

    private NamedTextColor getTierColor(int deaths) {
        if (deaths <= 0) return NamedTextColor.GREEN;
        if (deaths <= 2) return NamedTextColor.YELLOW;
        if (deaths <= 4) return NamedTextColor.RED;
        return NamedTextColor.DARK_RED;
    }

    private void applyTierEffects(Player player) {
        if (dataConfig.getBoolean("players." + player.getUniqueId() + ".dead", false)) return;

        int deaths = getDeaths(player.getUniqueId());
        NamedTextColor color = getTierColor(deaths);

        player.playerListName(Component.text(player.getName(), color));

        if (deaths <= 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 100, 0, true, false, true));
        } else if (deaths <= 2) {
            // Yellow Tier: Neutral
        } else if (deaths <= 4) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0, true, false, true));
        } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0, true, false, true));
            if (player.getLocation().getY() < -25.0) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 100, 0, true, false, true));
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(cleanserKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        UUID uuid = victim.getUniqueId();
        String path = "players." + uuid;

        int newDeaths = getDeaths(uuid) + 1;
        dataConfig.set(path + ".deaths", newDeaths);
        dataConfig.set(path + ".dead", true);
        dataConfig.set(path + ".deathLoc", victim.getLocation());
        saveData();

        String tierName = getTierName(newDeaths);
        NamedTextColor tierColor = getTierColor(newDeaths);

        Bukkit.getScheduler().runTaskLater(this, () -> {
            victim.spigot().respawn();
            victim.setGameMode(GameMode.SPECTATOR);
            victim.sendMessage(Component.text("YOU DIED! Total deaths: " + newDeaths + " (", NamedTextColor.RED)
                    .append(Component.text(tierName, tierColor, TextDecoration.BOLD))
                    .append(Component.text("). Wait for a friend to revive you!", NamedTextColor.RED)));
        }, 2L);
    }

    @EventHandler
    public void onTotemPop(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        EquipmentSlot hand = event.getHand();
        if (hand == null) return;

        ItemStack item = player.getInventory().getItem(hand);
        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(totemKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        if (player.isOp()) return;
        if (dataConfig.getBoolean("players." + player.getUniqueId() + ".dead", false)) {
            if (event.getNewGameMode() != GameMode.SPECTATOR) {
                event.setCancelled(true);
                player.sendMessage(Component.text("You are dead! Wait for a friend to revive you.", NamedTextColor.RED));
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        player.discoverRecipe(fragmentKey);
        player.discoverRecipe(totemKey);
        player.discoverRecipe(cleanserKey);

        if (dataConfig.getBoolean("players." + player.getUniqueId() + ".dead", false)) {
            player.setGameMode(GameMode.SPECTATOR);
        } else {
            applyTierEffects(player);
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        Player player = event.getPlayer();

        // 1. Soul Cleanser
        if (meta.getPersistentDataContainer().has(cleanserKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            UUID uuid = player.getUniqueId();
            int deaths = getDeaths(uuid);

            if (deaths <= 0) {
                player.sendMessage(Component.text("Your soul is already pure (Green Tier)!", NamedTextColor.GREEN));
                return;
            }

            int updatedDeaths;
            if (deaths >= 5) {
                updatedDeaths = 4;
            } else if (deaths >= 3) {
                updatedDeaths = 2;
            } else {
                updatedDeaths = 0;
            }

            dataConfig.set("players." + uuid + ".deaths", updatedDeaths);
            saveData();

            item.setAmount(item.getAmount() - 1);
            player.removePotionEffect(PotionEffectType.WEAKNESS);
            player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
            applyTierEffects(player);

            String newTier = getTierName(updatedDeaths);
            NamedTextColor newColor = getTierColor(updatedDeaths);
            player.sendMessage(Component.text("SOUL CLEANSED! You ascended to ", NamedTextColor.LIGHT_PURPLE)
                    .append(Component.text(newTier, newColor, TextDecoration.BOLD))
                    .append(Component.text("!", NamedTextColor.LIGHT_PURPLE)));
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.2f);
            player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.2);
            return;
        }

        // 2. Revive Totem
        if (item.getType() == Material.TOTEM_OF_UNDYING && meta.getPersistentDataContainer().has(totemKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);

            if (!meta.hasDisplayName() || meta.displayName() == null) {
                player.sendMessage(Component.text("Rename this totem in an Anvil to your friend's username first!", NamedTextColor.RED));
                return;
            }

            String targetName = PlainTextComponentSerializer.plainText()
                    .serialize(meta.displayName())
                    .trim();

            if (targetName.isEmpty() || targetName.equalsIgnoreCase("Revive Totem")) {
                player.sendMessage(Component.text("Rename this totem in an Anvil to your friend's username first!", NamedTextColor.RED));
                return;
            }

            // Find online player case-insensitively
            Player target = null;
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getName().equalsIgnoreCase(targetName)) {
                    target = online;
                    break;
                }
            }

            if (target == null) {
                player.sendMessage(Component.text(targetName + " must be online in Spectator mode to be revived!", NamedTextColor.RED));
                return;
            }

            String path = "players." + target.getUniqueId();
            boolean isMarkedDead = dataConfig.getBoolean(path + ".dead", false);
            boolean isSpectator = target.getGameMode() == GameMode.SPECTATOR;

            if (!isMarkedDead && !isSpectator) {
                player.sendMessage(Component.text(target.getName() + " is not currently dead!", NamedTextColor.RED));
                return;
            }

            Location deathLoc = dataConfig.getLocation(path + ".deathLoc");
            dataConfig.set(path + ".dead", false);
            saveData();

            item.setAmount(item.getAmount() - 1);
            if (deathLoc != null) {
                target.teleport(deathLoc);
            } else {
                target.teleport(player.getLocation());
            }

            target.setGameMode(GameMode.SURVIVAL);
            target.setHealth(20.0);
            target.setFoodLevel(20);

            target.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 4, true, true, true));
            target.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 100, 0, true, true, true));

            applyTierEffects(target);

            int deaths = getDeaths(target.getUniqueId());
            Bukkit.broadcast(Component.text("REVIVED! " + player.getName() + " brought back " + target.getName() + " (", NamedTextColor.GOLD)
                    .append(Component.text(getTierName(deaths), getTierColor(deaths), TextDecoration.BOLD))
                    .append(Component.text(")", NamedTextColor.GOLD)));
            target.getWorld().playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
            target.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0.2);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("tier")) {
            OfflinePlayer target;
            if (args.length == 0 && sender instanceof Player p) {
                target = p;
            } else if (args.length == 1) {
                target = Bukkit.getOfflinePlayer(args[0]);
            } else {
                sender.sendMessage(Component.text("Usage: /tier [player]", NamedTextColor.RED));
                return true;
            }

            int deaths = getDeaths(target.getUniqueId());
            String tierName = getTierName(deaths);
            NamedTextColor tierColor = getTierColor(deaths);
            String name = target.getName() != null ? target.getName() : args[0];

            sender.sendMessage(Component.text(name + "'s Soul Status: ", NamedTextColor.GRAY)
                    .append(Component.text(tierName, tierColor, TextDecoration.BOLD))
                    .append(Component.text(" (" + deaths + " total deaths)", NamedTextColor.GRAY)));
            return true;
        }

        if (!sender.isOp()) {
            sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        if (command.getName().equalsIgnoreCase("resetrevives") && args.length == 1) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            dataConfig.set("players." + target.getUniqueId(), null);
            saveData();
            if (target.isOnline() && target.getPlayer() != null) {
                Player onlineTarget = target.getPlayer();
                onlineTarget.setGameMode(GameMode.SURVIVAL);
                onlineTarget.removePotionEffect(PotionEffectType.WEAKNESS);
                onlineTarget.removePotionEffect(PotionEffectType.MINING_FATIGUE);
                applyTierEffects(onlineTarget);
            }
            sender.sendMessage(Component.text("Reset Soul Tier and death state for " + args[0], NamedTextColor.GREEN));
            return true;
        }

        if (command.getName().equalsIgnoreCase("resetallrevives")) {
            dataConfig.set("players", null);
            saveData();
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.setGameMode(GameMode.SURVIVAL);
                p.removePotionEffect(PotionEffectType.WEAKNESS);
                p.removePotionEffect(PotionEffectType.MINING_FATIGUE);
                applyTierEffects(p);
            }
            Bukkit.broadcast(Component.text("All player Soul Tiers and death states have been reset!", NamedTextColor.GREEN));
            return true;
        }
        return false;
    }
}
