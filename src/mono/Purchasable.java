package mono;

// Interface for board tiles/items that can be purchased, rented, and so on.
public interface Purchasable {

// Attempt to sell the property to the player (if available) return true if the purchaseable is successful, and return false otherwise.
    boolean buy(Player player);

// Returns the price of the property
    int getPrice();

// Returns the amount of rent owed
    int getRent();

// Returns the player who owns the tile/property
    Player getOwner();
}
