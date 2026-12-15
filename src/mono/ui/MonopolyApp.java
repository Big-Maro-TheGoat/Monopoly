package mono.ui;

import java.io.InputStream;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import mono.GameEngine;
import mono.Player;
import mono.UserManager;

public class MonopolyApp extends Application {

    private Stage primaryStage;
    private UserManager userManager;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.userManager = new UserManager();

        primaryStage.setTitle("Monopoly");
        
        InputStream iconStream = getClass().getResourceAsStream("/sprites/icon.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }
        showLobby();
        primaryStage.show();
    }

    public void showLobby() {
        LobbyView lobbyView = new LobbyView(userManager, this::startGame);
        Scene lobbyScene = new Scene(lobbyView.getView(), 900, 600);
        primaryStage.setScene(lobbyScene);
        primaryStage.centerOnScreen();
    }

public void startGame(GameEngine engine) {
    BoardView boardView = new BoardView(engine, this::showLobby);
    Scene boardScene = new Scene(boardView, 1420, 820);
    primaryStage.setScene(boardScene);
    primaryStage.centerOnScreen();
}

    public void startGame(List<Player> players) {
        GameEngine engine = new GameEngine(players, userManager);
        startGame(engine);
    }

    public static void main(String[] args) {
        launch(args);
    }
}