package mono;

    // Property Tiles (streets, railroads, utilities) which represents purchasable & trade-able tiles..
public class PropertyTile extends Tile implements Purchasable, Tradeable {

    private int price;
    private int rent;
    private Player owner;
    private ColorGroup color;

    // PropertyTile's constructor: It initializes everything.
    public PropertyTile(int position, String name, int price, int rent, ColorGroup color) {
        super(position, name, TileType.PROPERTY);
        this.price = price;
        this.rent = rent;
        this.color = color;
        this.owner = null;
    }

   // Once player lands on a property: if they do not own it and it is owned by SOMEBODY, they'll be forced to pay rent.
    @Override
    public void onLanded(Player player) {
        if (owner != null && owner != player) {
            player.updateBalance(-rent);
            owner.updateBalance(rent);
        }
    }

    // Purchase function for properties, it returns true if the purchase is successful
    // returns false if the purchase is unsuccessful. 
    @Override
    public boolean buy(Player player) {
        if (owner != null || player.getBalance() < price) { // Checks if the property is already taken (has an owner) or if the player does not have sufficient balance.
            return false;
        }
        player.updateBalance(-price);
        owner = player;
        return true;
    }

    // Only the current owner can give the property away, and only to a different, real player.
    @Override
    public boolean trade(Player sender, Player receiver) {
        if (this.owner != null && this.owner.equals(sender) && receiver != null && receiver != sender) { // This checks if the owner is not null, and if the owner is the sender, and if the receiver is not null, and if the receiver is not the sender.
            setOwner(receiver);
            return true;
        }
        return false;
    }

    // Returns the Property Trade Value (in double)
    @Override
    public double getTradeValue() {
        return (double) price;
    }

    // NEW METHOD: Was Requested By Marwan's GameEngine.java
    public boolean isOwned() {
        return owner != null;
    }

    // PropertyTiles Setters and Getters
    @Override
    public int getPrice() {
        return price;
    }

    @Override
    public int getRent() {
        return rent;
    }

    @Override
    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    // Needed by the UI to draw the color bar
    public ColorGroup getColor() {
        return color;
    }
}
