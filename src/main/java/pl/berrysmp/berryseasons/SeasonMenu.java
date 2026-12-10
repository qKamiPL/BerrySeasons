package pl.berrysmp.berryseasons;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class SeasonMenu implements Listener {

    private static final int[] TASK_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25};
    private static final int[] SHOP_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final BerrySeasonsPlugin plugin;

    public SeasonMenu(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        String seasonId = plugin.getSeasonManager().getCurrentSeasonId();
        String progressKey = plugin.getSeasonManager().getCurrentProgressKey();
        ConfigurationSection season = plugin.getSeasonManager().getCurrentSeason();
        SeasonMenuHolder holder = new SeasonMenuHolder(SeasonMenuHolder.MenuType.MAIN, seasonId);
        String title = season == null ? "&8BerrySeasons"
                : "&8BerrySeasons &7- " + season.getString("name", "");
        Inventory inventory = createInventory(holder, title);
        fill(inventory);

        if (season == null) {
            inventory.setItem(22, item(Material.BARRIER, "&cNo active season",
                    List.of("&7There is no seasonal event right now.",
                            "&7Check back during the next event.")));
        } else {
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(season.getString("description", "&7Seasonal event"));
            lore.add("");
            lore.add("&7Complete missions to earn &dBerryTokens&7.");
            inventory.setItem(4, item(material(season.getString("icon"), Material.CLOCK),
                    season.getString("name", "&dSeason"), lore));

            ConfigurationSection tasks = season.getConfigurationSection("tasks");
            if (tasks != null) {
                int index = 0;
                for (String taskId : tasks.getKeys(false)) {
                    if (index >= TASK_SLOTS.length) {
                        break;
                    }
                    ConfigurationSection task = tasks.getConfigurationSection(taskId);
                    if (task == null) {
                        continue;
                    }
                    int goal = Math.max(1, task.getInt("amount", 1));
                    int progress = Math.min(goal, plugin.getPlayerDataStore().getProgress(
                            player.getUniqueId(), progressKey, taskId));
                    int tokens = task.getInt("tokens", 0);
                    boolean complete = progress >= goal;
                    List<String> taskLore = new ArrayList<>();
                    taskLore.add("");
                    taskLore.add("&7Progress: &f" + progress + "&7/&f" + goal);
                    taskLore.add("&7Reward: &d" + tokens + " BerryTokens");
                    taskLore.add("");
                    taskLore.add(complete ? "&aCompleted" : "&eIn progress");
                    inventory.setItem(TASK_SLOTS[index++], item(
                            material(task.getString("icon"), Material.PAPER),
                            task.getString("name", taskId), taskLore));
                }
            }

            inventory.setItem(49, item(Material.EMERALD, "&a&lSeason Shop",
                    List.of("&7Spend your BerryTokens on event rewards.")));
        }

        inventory.setItem(47, item(Material.SUNFLOWER, "&dYour BerryTokens",
                List.of("&7Balance: &f"
                        + plugin.getPlayerDataStore().getTokens(player.getUniqueId()))));
        inventory.setItem(53, item(Material.BARRIER, "&cClose", List.of()));
        player.openInventory(inventory);
    }

    public void openShop(Player player) {
        String seasonId = plugin.getSeasonManager().getCurrentSeasonId();
        ConfigurationSection season = plugin.getSeasonManager().getCurrentSeason();
        if (season == null) {
            player.sendMessage(plugin.message("no-active-season"));
            return;
        }

        SeasonMenuHolder holder = new SeasonMenuHolder(SeasonMenuHolder.MenuType.SHOP, seasonId);
        Inventory inventory = createInventory(holder,
                "&8Season Shop &7- " + season.getString("name", ""));
        fill(inventory);
        inventory.setItem(4, item(Material.SUNFLOWER, "&dYour BerryTokens",
                List.of("&7Balance: &f"
                        + plugin.getPlayerDataStore().getTokens(player.getUniqueId()))));

        ConfigurationSection shop = season.getConfigurationSection("shop");
        if (shop != null) {
            int index = 0;
            for (String rewardId : shop.getKeys(false)) {
                if (index >= SHOP_SLOTS.length) {
                    break;
                }
                ConfigurationSection reward = shop.getConfigurationSection(rewardId);
                if (reward == null) {
                    continue;
                }
                int price = Math.max(0, reward.getInt("price", 0));
                List<String> lore = new ArrayList<>();
                for (String line : reward.getStringList("lore")) {
                    lore.add(line);
                }
                lore.add("");
                lore.add("&ePrice: &d" + price + " BerryTokens");
                lore.add("&7Click to purchase.");
                int slot = SHOP_SLOTS[index++];
                inventory.setItem(slot, item(material(reward.getString("icon"), Material.CHEST),
                        reward.getString("name", rewardId), lore));
                holder.getShopActions().put(slot, rewardId);
            }
        }

        inventory.setItem(45, item(Material.ARROW, "&eBack",
                List.of("&7Return to the season menu.")));
        inventory.setItem(53, item(Material.BARRIER, "&cClose", List.of()));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!(event.getView().getTopInventory().getHolder() instanceof SeasonMenuHolder holder)) {
            return;
        }

        event.setCancelled(true);
        if (event.getClickedInventory() == null
                || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == 53) {
            player.closeInventory();
            return;
        }

        if (holder.getType() == SeasonMenuHolder.MenuType.MAIN) {
            if (slot == 49 && holder.getSeasonId() != null) {
                openShop(player);
            }
            return;
        }

        if (slot == 45) {
            openMain(player);
            return;
        }

        String rewardId = holder.getShopActions().get(slot);
        if (rewardId != null) {
            purchase(player, holder.getSeasonId(), rewardId);
        }
    }

    private void purchase(Player player, String seasonId, String rewardId) {
        ConfigurationSection season = plugin.getSeasonManager().getSeason(seasonId);
        if (season == null) {
            return;
        }
        ConfigurationSection reward = season.getConfigurationSection("shop." + rewardId);
        if (reward == null) {
            return;
        }

        int price = Math.max(0, reward.getInt("price", 0));
        if (!plugin.getPlayerDataStore().trySpendTokens(player.getUniqueId(), price)) {
            String message = plugin.getConfig().getString("messages.not-enough-tokens",
                    "&cYou need {price} BerryTokens for this reward.");
            player.sendMessage(plugin.color(plugin.getConfig().getString("messages.prefix", ""))
                    + plugin.color(message.replace("{price}", String.valueOf(price))));
            return;
        }

        for (String command : reward.getStringList("commands")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    command.replace("{player}", player.getName()));
        }

        String rewardName = plugin.color(reward.getString("name", rewardId));
        String message = plugin.getConfig().getString("messages.reward-bought",
                "&aYou bought &e{reward}&a for &e{price} BerryTokens.");
        player.sendMessage(plugin.color(plugin.getConfig().getString("messages.prefix", ""))
                + plugin.color(message.replace("{reward}", rewardName)
                .replace("{price}", String.valueOf(price))));
        openShop(player);
    }

    private Inventory createInventory(SeasonMenuHolder holder, String title) {
        Inventory inventory = Bukkit.createInventory(holder, 54, plugin.color(title));
        holder.setInventory(inventory);
        return inventory;
    }

    private void fill(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, item(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()));
        }
        for (int row = 1; row <= 4; row++) {
            inventory.setItem(row * 9, item(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()));
            inventory.setItem(row * 9 + 8, item(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()));
        }
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(name));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(plugin.color(line));
            }
            meta.setLore(coloredLore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private Material material(String name, Material fallback) {
        Material material = name == null ? null : Material.matchMaterial(name);
        return material == null ? fallback : material;
    }
}
