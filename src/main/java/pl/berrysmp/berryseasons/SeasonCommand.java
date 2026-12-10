package pl.berrysmp.berryseasons;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SeasonCommand implements CommandExecutor, TabCompleter {

    private final BerrySeasonsPlugin plugin;

    public SeasonCommand(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("open")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can open the season menu.");
                return true;
            }
            if (!sender.hasPermission("berryseasons.use")) {
                sender.sendMessage(plugin.message("no-permission"));
                return true;
            }
            plugin.getSeasonMenu().openMain(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("shop")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can open the season shop.");
                return true;
            }
            if (!sender.hasPermission("berryseasons.use")) {
                sender.sendMessage(plugin.message("no-permission"));
                return true;
            }
            plugin.getSeasonMenu().openShop(player);
            return true;
        }

        if (!args[0].equalsIgnoreCase("admin")) {
            sendUsage(sender);
            return true;
        }

        if (!sender.hasPermission("berryseasons.admin")) {
            sender.sendMessage(plugin.message("no-permission"));
            return true;
        }
        if (args.length < 2) {
            sendAdminUsage(sender);
            return true;
        }

        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "start" -> {
                if (args.length < 3) {
                    sender.sendMessage(plugin.color("&cUsage: /season admin start <seasonId>"));
                    return true;
                }
                String id = args[2].toLowerCase(Locale.ROOT);
                if (!plugin.getSeasonManager().startManually(id)) {
                    String ids = String.join(", ", plugin.getSeasonManager().getSeasonIds());
                    sender.sendMessage(plugin.message("invalid-season").replace("{seasons}", ids));
                    return true;
                }
                sender.sendMessage(plugin.message("season-started").replace(
                        "{season}", plugin.getSeasonManager().getDisplayName(id)));
                return true;
            }
            case "stop" -> {
                plugin.getSeasonManager().stopManually();
                sender.sendMessage(plugin.message("season-stopped"));
                return true;
            }
            case "auto" -> {
                plugin.getSeasonManager().enableAutomaticMode();
                sender.sendMessage(plugin.message("auto-enabled"));
                return true;
            }
            case "reload" -> {
                plugin.reloadPluginData();
                sender.sendMessage(plugin.message("reloaded"));
                return true;
            }
            case "status" -> {
                SeasonManager manager = plugin.getSeasonManager();
                String mode = manager.isManualMode()
                        ? (manager.isManuallyStopped() ? "MANUAL / STOPPED" : "MANUAL")
                        : "AUTOMATIC";
                String active = manager.getCurrentSeasonId() == null
                        ? "none" : manager.getCurrentSeasonId();
                sender.sendMessage(plugin.color("&8[&dBerrySeasons&8] &7Mode: &f" + mode
                        + " &7| Active season: &f" + active));
                return true;
            }
            default -> sendAdminUsage(sender);
        }
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(plugin.color("&dBerrySeasons &7- /season, /season shop"));
        sender.sendMessage(plugin.color("&7Admin: /season admin <start|stop|auto|reload|status>"));
    }

    private void sendAdminUsage(CommandSender sender) {
        sender.sendMessage(plugin.color("&dBerrySeasons admin commands:"));
        sender.sendMessage(plugin.color("&7/season admin start <seasonId>"));
        sender.sendMessage(plugin.color("&7/season admin stop"));
        sender.sendMessage(plugin.color("&7/season admin auto"));
        sender.sendMessage(plugin.color("&7/season admin reload"));
        sender.sendMessage(plugin.color("&7/season admin status"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("open", "shop", "admin"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            return filter(List.of("start", "stop", "auto", "reload", "status"), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("admin")
                && args[1].equalsIgnoreCase("start")) {
            return filter(plugin.getSeasonManager().getSeasonIds(), args[2]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> values, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
