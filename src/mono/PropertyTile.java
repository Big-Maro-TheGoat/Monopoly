package mono;

    // Property Tiles (streets, railroads, utilities) which represents purchasable & trade-able tiles..
public class PropertyTile extends Tile implements Purchasable, Tradeable {

    private int price;
    private int rent;
    private Player owner;
    private ColorGroup color;


    public PropertyTile(int position, String name, int price, int rent, ColorGroup color) {
        super(position, name, TileType.PROPERTY);
        this.price = price;
        this.rent = rent;
        this.color = color;
        this.owner = null;
    }

   // if owned by someone pay rent
    @Override
    public void onLanded(Player player) {
        if (owner != null && owner != player) {
            player.updateBalance(-rent);
            owner.updateBalance(rent);
        }
    }

//purshace function
    @Override
    public boolean buy(Player player) {
        if (owner != null || player.getBalance() < price) {//checks if player is poor or prop has owner
            return false;
        }
        player.updateBalance(-price);
        owner = player;
        return true;
    }


    @Override
    public boolean trade(Player sender, Player receiver) {
        if (this.owner != null && this.owner.equals(sender) && receiver != null && receiver != sender) { 
            setOwner(receiver);
            return true;
        }
        return false;
    }

    
    @Override
    public double getTradeValue() {
        return (double) price;
    }

 
    public boolean isOwned() {
        return owner != null;
    }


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


    public ColorGroup getColor() {
        return color;
    }
}
