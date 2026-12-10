package pl.berrysmp.berryseasons;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class SeasonTaskService {

    private final BerrySeasonsPlugin plugin;

    public SeasonTaskService(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
    }

    public void progress(Player player, String type, String target, int amount) {
        String seasonId = plugin.getSeasonManager().getCurrentSeasonId();
        String progressKey = plugin.getSeasonManager().getCurrentProgressKey();
        ConfigurationSection season = plugin.getSeasonManager().getCurrentSeason();
        if (seasonId == null || progressKey == null || season == null || amount <= 0) {
            return;
        }

        ConfigurationSection tasks = season.getConfigurationSection("tasks");
        if (tasks == null) {
            return;
        }

        for (String taskId : tasks.getKeys(false)) {
            ConfigurationSection task = tasks.getConfigurationSection(taskId);
            if (task == null) {
                continue;
            }

            String requiredType = task.getString("type", "").trim();
            String requiredTarget = task.getString("target", "ANY").trim();
            if (!requiredType.equalsIgnoreCase(type)) {
                continue;
            }
            if (!requiredTarget.equalsIgnoreCase("ANY")
                    && !requiredTarget.equalsIgnoreCase(target)) {
                continue;
            }

            int goal = Math.max(1, task.getInt("amount", 1));
            int reward = Math.max(0, task.getInt("tokens", 0));
            boolean completed = plugin.getPlayerDataStore().addProgress(
                    player.getUniqueId(), progressKey, taskId, amount, goal, reward);

            if (completed) {
                String taskName = plugin.color(task.getString("name", taskId));
                String template = plugin.getConfig().getString("messages.mission-complete",
                        "&aMission completed: &e{task} &8(+{tokens} BerryTokens)");
                String message = template.replace("{task}", taskName)
                        .replace("{tokens}", String.valueOf(reward));
                player.sendMessage(plugin.color(plugin.getConfig().getString("messages.prefix", ""))
                        + plugin.color(message));

                if (plugin.getConfig().getBoolean("settings.completion-sound", true)) {
                    player.playSound(player.getLocation(),
                            org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.4f);
                }
            }
        }
    }

    public void processOnlineMinutes() {
        if (plugin.getSeasonManager().getCurrentSeasonId() == null) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            progress(player, "PLAY_TIME", "ANY", 1);
        }
    }
}
