package mono;

// Abstract class representing each tile in the 40-tile Monopoly board
public abstract class Tile {
    private String name;
    private int position;
    private TileType tileType;

// Constructor that initializes the shared attributes by all tiles (Special + PropertyTiles)
    public Tile(int position, String name, TileType tileType) {
        this.position = position;
        this.name = name;
        this.tileType = tileType;
    }

    public int getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public TileType getTileType() {
        return tileType;
    }


// Allows for polymorphism: As different tiles ( Special Tiles / Property Tiles) implement this to do a different behavior
    public abstract void onLanded(Player player);
}
