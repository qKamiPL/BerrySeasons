package pl.berrysmp.berryseasons;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class BerrySeasonsPlugin extends JavaPlugin {

    private SeasonManager seasonManager;
    private PlayerDataStore playerDataStore;
    private SeasonTaskService taskService;
    private SeasonMenu seasonMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("seasons.yml", false);
        saveResource("players.yml", false);

        seasonManager = new SeasonManager(this);
        playerDataStore = new PlayerDataStore(this);
        taskService = new SeasonTaskService(this);
        seasonMenu = new SeasonMenu(this);

        getServer().getPluginManager().registerEvents(new SeasonListener(this), this);
        getServer().getPluginManager().registerEvents(seasonMenu, this);

        SeasonCommand command = new SeasonCommand(this);
        if (getCommand("season") != null) {
            getCommand("season").setExecutor(command);
            getCommand("season").setTabCompleter(command);
        }

        long scheduleTicks = Math.max(10L,
                getConfig().getLong("settings.schedule-check-seconds", 60L)) * 20L;
        Bukkit.getScheduler().runTaskTimer(this, seasonManager::refreshAutomaticSeason,
                1L, scheduleTicks);

        Bukkit.getScheduler().runTaskTimer(this, taskService::processOnlineMinutes,
                1200L, 1200L);

        long saveTicks = Math.max(1L,
                getConfig().getLong("settings.storage-save-minutes", 5L)) * 1200L;
        Bukkit.getScheduler().runTaskTimer(this, playerDataStore::save,
                saveTicks, saveTicks);

        getLogger().info("BerrySeasons 1.0.0 enabled.");
        seasonManager.refreshAutomaticSeason();
    }

    @Override
    public void onDisable() {
        if (playerDataStore != null) {
            playerDataStore.save();
        }
        getLogger().info("BerrySeasons disabled.");
    }

    public void reloadPluginData() {
        reloadConfig();
        seasonManager.reload();
    }

    public String message(String path) {
        String prefix = getConfig().getString("messages.prefix", "&8[&dBerrySeasons&8] ");
        String message = getConfig().getString("messages." + path, "");
        return color(prefix + message);
    }

    public String color(String value) {
        return ChatColor.translateAlternateColorCodes('&', value == null ? "" : value);
    }

    public SeasonManager getSeasonManager() {
        return seasonManager;
    }

    public PlayerDataStore getPlayerDataStore() {
        return playerDataStore;
    }

    public SeasonTaskService getTaskService() {
        return taskService;
    }

    public SeasonMenu getSeasonMenu() {
        return seasonMenu;
    }
}
