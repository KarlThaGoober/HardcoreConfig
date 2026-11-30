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
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class HardcoreRevive extends JavaPlugin implements Listener {

    private NamespacedKey totemKey;
    private File dataFile;
    private FileConfiguration dataConfig;
    private static final int MAX_REVIVES = 3;

    @Override
    public void onEnable() {
        totemKey = new NamespacedKey(this, "revive_totem");
        loadData();
        registerRecipe();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("HardcoreRevive enabled!");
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

    private void registerRecipe() {
        ShapedRecipe recipe = new ShapedRecipe(totemKey, createReviveTotem());
        recipe.shape("DGD", "GNG", "DGD");
        recipe.setIngredient('D', Material.DIAMOND);
        recipe.setIngredient('G', Material.GOLD_INGOT);
        recipe.setIngredient('N', Material.NETHERITE_SCRAP);
        Bukkit.addRecipe(recipe);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        UUID uuid = victim.getUniqueId();
        String path = "players." + uuid;

        int used = dataConfig.getInt(path + ".revives", 0);
        dataConfig.set(path + ".dead", true);
        dataConfig.set(path + ".deathLoc", victim.getLocation());

        if (used >= MAX_REVIVES) {
            dataConfig.set(path + ".permDead", true);
        }
        saveData();

        Bukkit.getScheduler().runTaskLater(this, () -> {
            victim.spigot().respawn();
            victim.setGameMode(GameMode.SPECTATOR);
            if (used >= MAX_REVIVES) {
                victim.sendMessage(Component.text("GAME OVER! You used all 3/3 revives and are permanently in Spectator mode.", NamedTextColor.RED));
            } else {
                int left = MAX_REVIVES - used;
                victim.sendMessage(Component.text("YOU DIED! Locked in Spectator until revived. (" + left + "/3 revives left)", NamedTextColor.RED));
            }
        }, 2L);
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
        if (dataConfig.getBoolean("players." + player.getUniqueId() + ".dead", false)) {
            player.setGameMode(GameMode.SPECTATOR);
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.TOTEM_OF_UNDYING || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(totemKey, PersistentDataType.BYTE)) return;

        event.setCancelled(true);
        Player reviver = event.getPlayer();

        if (!meta.hasDisplayName()) {
            reviver.sendMessage(Component.text("Rename this totem in an Anvil to your friend's username first!", NamedTextColor.RED));
            return;
        }

        String targetName = PlainTextComponentSerializer.plainText().serialize(meta.displayName());
        if (targetName.equalsIgnoreCase("Revive Totem")) {
            reviver.sendMessage(Component.text("Rename this totem in an Anvil to your friend's username first!", NamedTextColor.RED));
            return;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null || !target.isOnline()) {
            reviver.sendMessage(Component.text(targetName + " must be online in Spectator mode to be revived!", NamedTextColor.RED));
            return;
        }

        String path = "players." + target.getUniqueId();
        if (dataConfig.getBoolean(path + ".permDead", false)) {
            reviver.sendMessage(Component.text(targetName + " has already used all 3/3 revives!", NamedTextColor.RED));
            return;
        }
        if (!dataConfig.getBoolean(path + ".dead", false)) {
            reviver.sendMessage(Component.text(targetName + " is not currently dead!", NamedTextColor.RED));
            return;
        }

        int used = dataConfig.getInt(path + ".revives", 0) + 1;
        Location deathLoc = dataConfig.getLocation(path + ".deathLoc");

        dataConfig.set(path + ".dead", false);
        dataConfig.set(path + ".revives", used);
        saveData();

        item.setAmount(item.getAmount() - 1);
        if (deathLoc != null) target.teleport(deathLoc);
        target.setGameMode(GameMode.SURVIVAL);
        target.setHealth(20.0);
        target.setFoodLevel(20);

        Bukkit.broadcast(Component.text("REVIVED! " + reviver.getName() + " brought back " + target.getName() + " (" + used + "/3 revives used)", NamedTextColor.GOLD));
        target.getWorld().playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) return true;

        if (command.getName().equalsIgnoreCase("resetrevives") && args.length == 1) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            dataConfig.set("players." + target.getUniqueId(), null);
            saveData();
            if (target.isOnline() && target.getPlayer() != null) {
                target.getPlayer().setGameMode(GameMode.SURVIVAL);
            }
            sender.sendMessage(Component.text("Reset revives and death state for " + args[0], NamedTextColor.GREEN));
            return true;
        }

        if (command.getName().equalsIgnoreCase("resetallrevives")) {
            dataConfig.set("players", null);
            saveData();
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.setGameMode(GameMode.SURVIVAL);
            }
            Bukkit.broadcast(Component.text("All player revives and death states have been reset!", NamedTextColor.GREEN));
            return true;
        }
        return false;
    }
}
