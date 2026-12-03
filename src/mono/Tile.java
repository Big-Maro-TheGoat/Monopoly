package mono;

/**
 * Abstract base class representing a single space on the 40-tile Monopoly board.
 */
public abstract class Tile {
    private String name;
    private int position;
    private TileType tileType;

    /**
     * Constructor: Initializes common state shared by all board tiles.
     */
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

    /**
     * Polymorphic hook triggered automatically by GameEngine whenever a Player lands on this tile.
     * Each concrete subclass implements its own game rule behavior.
     */
    public abstract void onLanded(Player player);
}