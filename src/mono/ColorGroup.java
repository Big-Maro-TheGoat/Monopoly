package mono;

//colors for groups for ui
public enum ColorGroup {
    BROWN,
    LIGHT_BLUE,
    PINK,
    ORANGE,
    RED,
    YELLOW,
    GREEN,
    DARK_BLUE,
    RAILROAD,
    UTILITY;
    public boolean isBuildable() {
        return this != RAILROAD && this != UTILITY;
    }
}
