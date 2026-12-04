package mono;

// Interface for board tiles/items that can be purchased, rented, and so on.
public interface Purchasable {

    boolean buy(Player player);

    int getPrice();

    int getRent();

    Player getOwner();
}
