package pl.berrysmp.berryseasons;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerFishEvent;

public final class SeasonListener implements Listener {

    private final BerrySeasonsPlugin plugin;

    public SeasonListener(BerrySeasonsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        plugin.getTaskService().progress(event.getPlayer(), "BREAK_BLOCK",
                event.getBlock().getType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || event.getEntityType() == EntityType.PLAYER) {
            return;
        }
        plugin.getTaskService().progress(killer, "KILL_ENTITY",
                event.getEntityType().name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            plugin.getTaskService().progress(event.getPlayer(), "FISH", "ANY", 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            plugin.getTaskService().progress(player, "CRAFT_ITEM",
                    event.getRecipe().getResult().getType().name(),
                    Math.max(1, event.getRecipe().getResult().getAmount()));
        }
    }
}
