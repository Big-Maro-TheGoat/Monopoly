package mono.ui;

import java.io.InputStream;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.layout.StackPane;

public class SpriteHelper {

    public static final String[] SPRITE_PATHS = {
        "/sprites/player1.png",
        "/sprites/player2.png",
        "/sprites/player3.png",
        "/sprites/player4.png",
        "/sprites/player5.png",
        "/sprites/player6.png"
    };

    public static final String[] FALLBACK_COLORS = {
        "#EA2227", "#1D4ED8", "#2A9D8F", "#E9A825", "#7B2CBF", "#FB5607"
    };

    public static Node createSpriteNode(int index, double size) {
        String path = SPRITE_PATHS[index % SPRITE_PATHS.length];
        InputStream stream = SpriteHelper.class.getResourceAsStream(path);
        if (stream != null) {
            ImageView iv = new ImageView(new Image(stream));
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            return iv;
        }
        Circle circle = new Circle(size / 2.2, Color.web(FALLBACK_COLORS[index % FALLBACK_COLORS.length]));
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);
        return new StackPane(circle);
    }
}