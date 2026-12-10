package pl.berrysmp.berryseasons;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public final class SeasonMenuHolder implements InventoryHolder {

    public enum MenuType {
        MAIN,
        SHOP
    }

    private final MenuType type;
    private final String seasonId;
    private final Map<Integer, String> shopActions = new HashMap<>();
    private Inventory inventory;

    public SeasonMenuHolder(MenuType type, String seasonId) {
        this.type = type;
        this.seasonId = seasonId;
    }

    public MenuType getType() {
        return type;
    }

    public String getSeasonId() {
        return seasonId;
    }

    public Map<Integer, String> getShopActions() {
        return shopActions;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
