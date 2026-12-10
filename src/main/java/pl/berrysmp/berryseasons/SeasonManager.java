package pl.berrysmp.berryseasons;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class SeasonManager {

    private final BerrySeasonsPlugin plugin;
    private File file;
    private YamlConfiguration seasons;
    private String currentSeasonId;
    private boolean manualMode;
    private boolean manuallyStopped;

    public SeasonManager(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        file = new File(plugin.getDataFolder(), "seasons.yml");
        if (!file.exists()) {
            plugin.saveResource("seasons.yml", false);
        }
        seasons = YamlConfiguration.loadConfiguration(file);
        if (!manualMode) {
            refreshAutomaticSeason();
        }
    }

    public void refreshAutomaticSeason() {
        if (manualMode) {
            return;
        }
        if (!plugin.getConfig().getBoolean("settings.auto-schedule", true)) {
            currentSeasonId = null;
            return;
        }

        LocalDate today = LocalDate.now();
        int current = today.getMonthValue() * 100 + today.getDayOfMonth();
        String selected = null;

        for (String id : getSeasonIds()) {
            ConfigurationSection section = getSeason(id);
            if (section == null) {
                continue;
            }

            try {
                int start = toMonthDay(section.getString("start", ""));
                int end = toMonthDay(section.getString("end", ""));
                boolean active = start <= end
                        ? current >= start && current <= end
                        : current >= start || current <= end;
                if (active) {
                    selected = id;
                    break;
                }
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Invalid date range for season '" + id
                        + "'. Use MM-dd in seasons.yml.");
            }
        }

        currentSeasonId = selected;
    }

    private int toMonthDay(String value) {
        String[] parts = value.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Expected MM-dd");
        }
        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);
        LocalDate.of(2000, month, day);
        return month * 100 + day;
    }

    public String getCurrentProgressKey() {
        if (currentSeasonId == null) {
            return null;
        }

        LocalDate today = LocalDate.now();
        ConfigurationSection section = getCurrentSeason();
        try {
            int start = toMonthDay(section.getString("start", ""));
            int end = toMonthDay(section.getString("end", ""));
            int current = today.getMonthValue() * 100 + today.getDayOfMonth();
            int seasonYear = start > end && current <= end
                    ? today.getYear() - 1 : today.getYear();
            return currentSeasonId + "-" + seasonYear;
        } catch (RuntimeException exception) {
            return currentSeasonId + "-" + today.getYear();
        }
    }

    public boolean startManually(String id) {
        if (getSeason(id) == null) {
            return false;
        }
        manualMode = true;
        manuallyStopped = false;
        currentSeasonId = id;
        return true;
    }

    public void stopManually() {
        manualMode = true;
        manuallyStopped = true;
        currentSeasonId = null;
    }

    public void enableAutomaticMode() {
        manualMode = false;
        manuallyStopped = false;
        refreshAutomaticSeason();
    }

    public boolean isManualMode() {
        return manualMode;
    }

    public boolean isManuallyStopped() {
        return manuallyStopped;
    }

    public String getCurrentSeasonId() {
        return currentSeasonId;
    }

    public ConfigurationSection getCurrentSeason() {
        return currentSeasonId == null ? null : getSeason(currentSeasonId);
    }

    public ConfigurationSection getSeason(String id) {
        if (id == null || seasons == null) {
            return null;
        }
        return seasons.getConfigurationSection("seasons." + id.toLowerCase());
    }

    public List<String> getSeasonIds() {
        ConfigurationSection section = seasons == null
                ? null : seasons.getConfigurationSection("seasons");
        return section == null ? new ArrayList<>() : new ArrayList<>(section.getKeys(false));
    }

    public String getDisplayName(String id) {
        ConfigurationSection section = getSeason(id);
        return section == null ? id : plugin.color(section.getString("name", id));
    }

    public void save() {
        try {
            seasons.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save seasons.yml: " + exception.getMessage());
        }
    }
}
