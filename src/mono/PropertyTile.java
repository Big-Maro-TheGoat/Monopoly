package mono;

    // Property Tiles (streets, railroads, utilities) which represents purchasable & trade-able tiles..
public class PropertyTile extends Tile implements Purchasable, Tradeable {

    private int price;
    private int rent;
    private Player owner;
    private ColorGroup color;
    private int houses;
    private boolean hasHotel;
    private int houseCost;
    private static int globalRentMultiplier = 1;

    public PropertyTile(int position, String name, int price, int rent, ColorGroup color) {
        super(position, name, TileType.PROPERTY);
        this.price = price;
        this.rent = rent;
        this.color = color;
        this.owner = null;
        this.houses = 0;
        this.hasHotel = false;
        this.houseCost = calculateHouseCost(position);
    }

   // if owned by someone pay rent
@Override
    public void onLanded(Player player) {
        if (owner != null && owner != player) {
            int currentRent = getRent();
            player.updateBalance(-currentRent);
            owner.updateBalance(currentRent);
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
        if (hasBuildings()) {
            return false;
        }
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
        int base;
        if (hasHotel) {
            base = rent * 15;
        } else {
            switch (houses) {
                case 1: base = rent * 3; break;
                case 2: base = rent * 5; break;
                case 3: base = rent * 8; break;
                case 4: base = rent * 11; break;
                default: base = rent; break;
            }
        }
        return base * globalRentMultiplier;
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
    
    
    private int calculateHouseCost(int pos) {
        if (pos < 10) return 50;
        if (pos < 20) return 100;
        if (pos < 30) return 150;
        return 200;
    }

    public boolean buildHouse(Player player) {
        if (owner == null || !owner.equals(player)) return false;
        if (hasHotel || houses >= 4) return false;
        if (player.getBalance() < houseCost) return false;

        player.updateBalance(-houseCost);
        houses++;
        return true;
    }

    public boolean buildHotel(Player player) {
        if (owner == null || !owner.equals(player)) return false;
        if (hasHotel || houses < 4) return false;
        if (player.getBalance() < houseCost) return false;

        player.updateBalance(-houseCost);
        houses = 0;
        hasHotel = true;
        return true;
    }

    public boolean hasBuildings() {
        return houses > 0 || hasHotel;
    }

    public int getBaseRent() {
        return rent;
    }

    public int getHouses() {
        return houses;
    }

    public boolean hasHotel() {
        return hasHotel;
    }

    public int getHouseCost() {
        return houseCost;
    }

    public String getBuildingLabel() {
        if (hasHotel) return "HOTEL";
        if (houses > 0) return houses + "H";
        return "-";
    }
    
    public static int getGlobalRentMultiplier() {
        return globalRentMultiplier;
    }

    public static void setGlobalRentMultiplier(int multiplier) {
        globalRentMultiplier = Math.max(1, multiplier);
    }
    
}
