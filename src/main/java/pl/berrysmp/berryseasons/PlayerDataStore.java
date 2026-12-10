package pl.berrysmp.berryseasons;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class PlayerDataStore {

    private final BerrySeasonsPlugin plugin;
    private final File file;
    private final YamlConfiguration data;

    public PlayerDataStore(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
        file = new File(plugin.getDataFolder(), "players.yml");
        if (!file.exists()) {
            plugin.saveResource("players.yml", false);
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    private String playerPath(UUID uuid) {
        return "players." + uuid;
    }

    public int getTokens(UUID uuid) {
        return data.getInt(playerPath(uuid) + ".tokens", 0);
    }

    public int getProgress(UUID uuid, String seasonId, String taskId) {
        return data.getInt(playerPath(uuid) + ".progress." + seasonId + "." + taskId, 0);
    }

    public boolean addProgress(UUID uuid, String seasonId, String taskId,
                               int increment, int target, int tokenReward) {
        if (increment <= 0 || target <= 0) {
            return false;
        }

        String base = playerPath(uuid);
        String progressPath = base + ".progress." + seasonId + "." + taskId;
        String completedPath = base + ".completed." + seasonId + "." + taskId;

        if (data.getBoolean(completedPath, false)) {
            return false;
        }

        int oldProgress = data.getInt(progressPath, 0);
        int newProgress = Math.min(target, oldProgress + increment);
        data.set(progressPath, newProgress);

        if (newProgress >= target) {
            data.set(completedPath, true);
            data.set(base + ".tokens", getTokens(uuid) + Math.max(0, tokenReward));
            save();
            return true;
        }
        return false;
    }

    public boolean trySpendTokens(UUID uuid, int amount) {
        if (amount < 0 || getTokens(uuid) < amount) {
            return false;
        }
        data.set(playerPath(uuid) + ".tokens", getTokens(uuid) - amount);
        save();
        return true;
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save players.yml: " + exception.getMessage());
        }
    }
}
