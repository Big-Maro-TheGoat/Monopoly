package mono.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mono.GameEngine;
import mono.Player;
import mono.User;

import java.util.Arrays;
import java.util.List;

public class BoardTestApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        List<Player> players = Arrays.asList(
            new Player(new User("1", "Nour", "nour@test.com")),
            new Player(new User("2", "Marwan", "marwan@test.com")),
            new Player(new User("3", "Ali", "ali@test.com")), // 4
            new Player(new User("4","Ismail","ismail@test.com"))
        );

        // Passing null for UserManager so test runs don't overwrite users.csv
        GameEngine engine = new GameEngine(players, null);
        BoardView boardView = new BoardView(engine);

        Scene scene = new Scene(boardView, 1220, 820);
        primaryStage.setTitle("Monopoly - Game Board");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.setFullScreenExitHint("");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}