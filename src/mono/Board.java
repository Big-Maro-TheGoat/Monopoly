package mono;
import java.util.ArrayList;
import java.util.List;

public class Board {

    private Tile[] tiles;

    
    public Board() {
        this.tiles = new Tile[40];
        initializeBoard();
    }


    public void initializeBoard() {
    
//side 1
        tiles[0] = new SpecialTile(0, "GO", TileType.CORNER, 0);
        tiles[1] = new PropertyTile(1, "Mediterranean Avenue", 60, 2, ColorGroup.BROWN);
        tiles[2] = new SpecialTile(2, "Community Chest", TileType.COMMUNITY_CHEST, 0);
        tiles[3] = new PropertyTile(3, "Baltic Avenue", 60, 4, ColorGroup.BROWN);
        tiles[4] = new SpecialTile(4, "Income Tax", TileType.TAX, 200);
        tiles[5] = new PropertyTile(5, "Reading Railroad", 200, 25, ColorGroup.RAILROAD);
        tiles[6] = new PropertyTile(6, "Oriental Avenue", 100, 6, ColorGroup.LIGHT_BLUE);
        tiles[7] = new SpecialTile(7, "Chance", TileType.CHANCE, 0);
        tiles[8] = new PropertyTile(8, "Vermont Avenue", 100, 6, ColorGroup.LIGHT_BLUE);
        tiles[9] = new PropertyTile(9, "Connecticut Avenue", 120, 8, ColorGroup.LIGHT_BLUE);

        // side 2 
        tiles[10] = new SpecialTile(10, "Jail / Just Visiting", TileType.CORNER, 0);
        tiles[11] = new PropertyTile(11, "St. Charles Place", 140, 10, ColorGroup.PINK);
        tiles[12] = new PropertyTile(12, "Electric Company", 150, 28, ColorGroup.UTILITY);
        tiles[13] = new PropertyTile(13, "States Avenue", 140, 10, ColorGroup.PINK);
        tiles[14] = new PropertyTile(14, "Virginia Avenue", 160, 12, ColorGroup.PINK);
        tiles[15] = new PropertyTile(15, "Pennsylvania Railroad", 200, 25, ColorGroup.RAILROAD);
        tiles[16] = new PropertyTile(16, "St. James Place", 180, 14, ColorGroup.ORANGE);
        tiles[17] = new SpecialTile(17, "Community Chest", TileType.COMMUNITY_CHEST, 0);
        tiles[18] = new PropertyTile(18, "Tennessee Avenue", 180, 14, ColorGroup.ORANGE);
        tiles[19] = new PropertyTile(19, "New York Avenue", 200, 16, ColorGroup.ORANGE);

        //side3
        tiles[20] = new SpecialTile(20, "Free Parking", TileType.CORNER, 0);
        tiles[21] = new PropertyTile(21, "Kentucky Avenue", 220, 18, ColorGroup.RED);
        tiles[22] = new SpecialTile(22, "Chance", TileType.CHANCE, 0);
        tiles[23] = new PropertyTile(23, "Indiana Avenue", 220, 18, ColorGroup.RED);
        tiles[24] = new PropertyTile(24, "Illinois Avenue", 240, 20, ColorGroup.RED);
        tiles[25] = new PropertyTile(25, "B&O Railroad", 200, 25, ColorGroup.RAILROAD);
        tiles[26] = new PropertyTile(26, "Atlantic Avenue", 260, 22, ColorGroup.YELLOW);
        tiles[27] = new PropertyTile(27, "Ventnor Avenue", 260, 22, ColorGroup.YELLOW);
        tiles[28] = new PropertyTile(28, "Water Works", 150, 28, ColorGroup.UTILITY);
        tiles[29] = new PropertyTile(29, "Marvin Gardens", 280, 24, ColorGroup.YELLOW);

        //  side4
        tiles[30] = new SpecialTile(30, "Go To Jail", TileType.CORNER, 0);
        tiles[31] = new PropertyTile(31, "Pacific Avenue", 300, 26, ColorGroup.GREEN);
        tiles[32] = new PropertyTile(32, "North Carolina Avenue", 300, 26, ColorGroup.GREEN);
        tiles[33] = new SpecialTile(33, "Community Chest", TileType.COMMUNITY_CHEST, 0);
        tiles[34] = new PropertyTile(34, "Pennsylvania Avenue", 320, 28, ColorGroup.GREEN);
        tiles[35] = new PropertyTile(35, "Short Line", 200, 25, ColorGroup.RAILROAD);
        tiles[36] = new SpecialTile(36, "Chance", TileType.CHANCE, 0);
        tiles[37] = new PropertyTile(37, "Park Place", 350, 35, ColorGroup.DARK_BLUE);
        tiles[38] = new SpecialTile(38, "Luxury Tax", TileType.TAX, 100);
        tiles[39] = new PropertyTile(39, "Boardwalk", 400, 50, ColorGroup.DARK_BLUE);

    }

   //return tile at postion
    public Tile getTile(int position) {
        if (position < 0 || position >= tiles.length) {
            throw new IndexOutOfBoundsException("Invalid Board Position: " + position);

        }
        return tiles[position];
    }

 
    public int getTileCount() {
        return tiles.length;
    }
    
    public List<PropertyTile> getPropertiesByColor(ColorGroup color) {
        List<PropertyTile> group = new ArrayList<>();
        if (color == null) return group;

        for (Tile t : tiles) {
            if (t instanceof PropertyTile) {
                PropertyTile prop = (PropertyTile) t;
                if (prop.getColor() == color) {
                    group.add(prop);
                }
            }
        }
        return group;
    }

    public boolean ownsFullColorSet(Player player, ColorGroup color) {
        if (player == null || color == null || !color.isBuildable()) {
            return false;
        }
        List<PropertyTile> group = getPropertiesByColor(color);
        if (group.isEmpty()) return false;

        for (PropertyTile prop : group) {
            if (prop.getOwner() == null || !prop.getOwner().equals(player)) {
                return false;
            }
        }
        return true;
    }

    public boolean colorGroupHasBuildings(ColorGroup color) {
        for (PropertyTile prop : getPropertiesByColor(color)) {
            if (prop.hasBuildings()) {
                return true;
            }
        }
        return false;
    }
    
    
}
