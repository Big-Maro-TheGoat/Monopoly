package mono.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import mono.*;

import java.io.InputStream;
import java.net.URL;
import java.util.*;

public class BoardView extends BorderPane {

    private static final double BOARD_SIZE = 720.0;
    private static final double CORNER_SIZE = 94.0;
    private static final double TILE_SIZE = (BOARD_SIZE - 2 * CORNER_SIZE) / 9.0;
    private static final double SPRITE_SIZE = 34.0;

    private static final String[] SPRITE_PATHS = {
        "/sprites/player1.png",
        "/sprites/player2.png",
        "/sprites/player3.png",
        "/sprites/player4.png",
        "/sprites/player5.png",
        "/sprites/player6.png"
    };

    private static final String[] FALLBACK_COLORS = {
        "#EA2227", "#1D4ED8", "#2A9D8F", "#E9A825", "#7B2CBF", "#FB5607"
    };

    private final GameEngine engine;
    private final Runnable onBackToLobby;

    // Board & Sprites
    private final Pane boardPane;
    private final Map<Player, Node> playerSprites = new HashMap<>();

    // Left Sidebar (Player info + Owned Property Tables)
    private final Map<Player, Label> playerStatusLabels = new HashMap<>();
    private final Map<Player, TableView<PropertyTile>> playerTables = new HashMap<>();
    private final Map<Player, VBox> playerBoxes = new HashMap<>();

    // Right Sidebar (Active turn, Dice, Current Tile, Log, Buttons)
    private final StackPane activeAvatarHolder = new StackPane();
    private final Label activePlayerLabel = new Label();
    private final Label die1Label = new Label("1");
    private final Label die2Label = new Label("1");
    private final HBox diceBox;
    private final Label currentTileLabel = new Label();
    private final TextArea logArea = new TextArea();

    private final Button rollBtn = new Button("ROLL DICE");
    private final Button buyBtn = new Button("BUY PROPERTY");
    private final Button bailBtn = new Button("PAY BAIL ($50)");
    private final Button tradeBtn = new Button("TRADE");
    private final Button endTurnBtn = new Button("END TURN");

    // Game Over Overlay
    private final VBox gameOverOverlay;
    private final Label winnerLabel = new Label();
    private final VBox summaryBox = new VBox(6);

    public BoardView(GameEngine engine) {
        this(engine, null);
    }

    public BoardView(GameEngine engine, Runnable onBackToLobby) {
        this.engine = engine;
        this.onBackToLobby = onBackToLobby;
        this.setPrefSize(1420, 820);

        URL cssUrl = getClass().getResource("Styles.css");
        if (cssUrl != null) {
            this.getStylesheets().add(cssUrl.toExternalForm());
        }

        // --- CENTER: Board Image + Player Sprites + Game Over Overlay ---
        boardPane = new Pane();
        boardPane.setPrefSize(BOARD_SIZE, BOARD_SIZE);
        boardPane.setMaxSize(BOARD_SIZE, BOARD_SIZE);

        boardPane.getChildren().add(createBoardBackground());
        initPlayerSprites();

        Label gameOverTitle = new Label("GAME OVER");
        gameOverTitle.setId("gameOverTitle");
        winnerLabel.setId("winnerLabel");
        summaryBox.setAlignment(Pos.CENTER);

        Button backToLobbyBtn = new Button("BACK TO LOBBY");
        backToLobbyBtn.setVisible(onBackToLobby != null);
        backToLobbyBtn.setManaged(onBackToLobby != null);
        backToLobbyBtn.setOnAction(e -> {
            if (this.onBackToLobby != null) {
                this.onBackToLobby.run();
            }
        });

        gameOverOverlay = new VBox(14, gameOverTitle, winnerLabel, summaryBox, backToLobbyBtn);
        gameOverOverlay.setAlignment(Pos.CENTER);
        gameOverOverlay.getStyleClass().add("gameover-overlay");
        gameOverOverlay.setVisible(false);
        gameOverOverlay.setManaged(false);

        StackPane centerStack = new StackPane(boardPane, gameOverOverlay);
        centerStack.setPadding(new Insets(4));
        this.setCenter(centerStack);

        // --- LEFT: Players & Owned Properties Tables ---
        this.setLeft(buildLeftSidebar());

        // --- RIGHT: Controls, Dice, Tile Info, Log ---
        die1Label.getStyleClass().add("die-box");
        die2Label.getStyleClass().add("die-box");
        diceBox = new HBox(12, die1Label, die2Label);
        diceBox.setAlignment(Pos.CENTER);

        this.setRight(buildRightSidebar());

        wireButtonActions();

        appendLog(engine.getLastMessage());
        refreshUI(false);
    }

    private Node createBoardBackground() {
        InputStream stream = getClass().getResourceAsStream("/images/board.jpg");
        if (stream != null) {
            ImageView iv = new ImageView(new Image(stream));
            iv.setFitWidth(BOARD_SIZE);
            iv.setFitHeight(BOARD_SIZE);
            iv.setPreserveRatio(true);
            return iv;
        }
        // Fallback placeholder if /images/board.jpg is not added yet
        StackPane placeholder = new StackPane(new Label("Place board.jpg in /images/board.jpg"));
        placeholder.setPrefSize(BOARD_SIZE, BOARD_SIZE);
        placeholder.setStyle("-fx-background-color: #B8D8BE; -fx-border-color: black; -fx-border-width: 3;");
        return placeholder;
    }

    private Node createSpriteNode(int playerIndex, double size) {
        String path = SPRITE_PATHS[playerIndex % SPRITE_PATHS.length];
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            ImageView iv = new ImageView(new Image(stream));
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            return iv;
        }
        // Fallback colored token if sprite image is not added yet
        Circle circle = new Circle(size / 2.2, Color.web(FALLBACK_COLORS[playerIndex % FALLBACK_COLORS.length]));
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);
        return new StackPane(circle);
    }

    private void initPlayerSprites() {
        List<Player> players = engine.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            Node sprite = createSpriteNode(i, SPRITE_SIZE);
            double[] pos = calculateSpritePosition(p.getPosition(), i);
            sprite.setLayoutX(pos[0]);
            sprite.setLayoutY(pos[1]);
            playerSprites.put(p, sprite);
            boardPane.getChildren().add(sprite);
        }
    }

    private VBox buildLeftSidebar() {
        VBox left = new VBox(10);
        left.setPadding(new Insets(10));
        left.setPrefWidth(310);

        List<Player> players = engine.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);

            Node avatar = createSpriteNode(i, 26);
            Label statusLbl = new Label();
            statusLbl.setId("heading3");
            playerStatusLabels.put(p, statusLbl);

            HBox header = new HBox(8, avatar, statusLbl);
            header.setAlignment(Pos.CENTER_LEFT);

            TableView<PropertyTile> table = createPropertyTable();
            table.setPrefHeight(130);
            playerTables.put(p, table);

            VBox playerBox = new VBox(4, header, table);
            playerBox.setPadding(new Insets(6));
            playerBox.getStyleClass().add("player-box");
            playerBoxes.put(p, playerBox);

            left.getChildren().add(playerBox);
        }

        ScrollPane scroll = new ScrollPane(left);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #CDE6D0; -fx-background-color: #CDE6D0;");

        VBox wrapper = new VBox(scroll);
        wrapper.setPrefWidth(320);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private TableView<PropertyTile> createPropertyTable() {
        TableView<PropertyTile> table = new TableView<>();
        table.setSelectionModel(null);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PropertyTile, String> nameCol = new TableColumn<>("Property");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<PropertyTile, Number> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getPrice()));

        TableColumn<PropertyTile, Number> rentCol = new TableColumn<>("Rent");
        rentCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getRent()));

        TableColumn<PropertyTile, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getColor().toString()));

        table.getColumns().addAll(nameCol, priceCol, rentCol, colorCol);
        return table;
    }

    private VBox buildRightSidebar() {
        activePlayerLabel.setId("playerName");
        HBox turnHeader = new HBox(10, activeAvatarHolder, activePlayerLabel);
        turnHeader.setAlignment(Pos.CENTER);

        Label diceTitle = new Label("LAST DICE ROLL");
        diceTitle.setId("heading3");

        Label squareTitle = new Label("CURRENT SQUARE");
        squareTitle.setId("heading3");
        currentTileLabel.setWrapText(true);
        currentTileLabel.getStyleClass().add("tile-info-label");

        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setPrefHeight(160);
        logArea.getStyleClass().add("game-log");

        for (Button btn : Arrays.asList(rollBtn, buyBtn, bailBtn, tradeBtn, endTurnBtn)) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        VBox buttonsBox = new VBox(10, rollBtn, buyBtn, bailBtn, tradeBtn, endTurnBtn);
        buttonsBox.setAlignment(Pos.CENTER);

        VBox right = new VBox(14, turnHeader, diceTitle, diceBox, squareTitle, currentTileLabel, buttonsBox, logArea);
        right.setAlignment(Pos.TOP_CENTER);
        right.setPadding(new Insets(16));
        right.setPrefWidth(300);
        return right;
    }

    private void wireButtonActions() {
        rollBtn.setOnAction(e -> {
            animateDice();
            engine.rollAndMove();
            appendLog(engine.getLastMessage());
            refreshUI(true);

            if (!engine.isGameOver() && engine.canBuyCurrentProperty()) {
                showBuyPropertyDialog();
            }
        });

        buyBtn.setOnAction(e -> {
            if (engine.canBuyCurrentProperty()) {
                engine.buyCurrentProperty();
                appendLog(engine.getLastMessage());
                refreshUI(false);
            }
        });

        bailBtn.setOnAction(e -> {
            engine.payJailBail();
            appendLog(engine.getLastMessage());
            refreshUI(false);
        });

        tradeBtn.setOnAction(e -> showTradeDialog());

        endTurnBtn.setOnAction(e -> {
            engine.endTurn();
            appendLog(engine.getLastMessage());
            refreshUI(false);
        });
    }

    private void animateDice() {
        RotateTransition rt = new RotateTransition(Duration.millis(220), diceBox);
        rt.setByAngle(360);
        rt.setCycleCount(1);
        rt.play();
    }

    private void animateSpriteMove(Node sprite, double targetX, double targetY) {
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.millis(420),
                new KeyValue(sprite.layoutXProperty(), targetX, Interpolator.EASE_BOTH),
                new KeyValue(sprite.layoutYProperty(), targetY, Interpolator.EASE_BOTH)
            )
        );
        timeline.play();
    }

    /**
     * Maps board index 0-39 to (x, y) pixel coordinates on the board image.
     */
    private double[] calculateSpritePosition(int tileIndex, int playerIndex) {
        double cx, cy;
        if (tileIndex == 0) {
            cx = BOARD_SIZE - CORNER_SIZE / 2.0;
            cy = BOARD_SIZE - CORNER_SIZE / 2.0;
        } else if (tileIndex < 10) {
            cx = BOARD_SIZE - CORNER_SIZE - (tileIndex - 0.5) * TILE_SIZE;
            cy = BOARD_SIZE - CORNER_SIZE / 2.0;
        } else if (tileIndex == 10) {
            cx = CORNER_SIZE / 2.0;
            cy = BOARD_SIZE - CORNER_SIZE / 2.0;
        } else if (tileIndex < 20) {
            cx = CORNER_SIZE / 2.0;
            cy = BOARD_SIZE - CORNER_SIZE - (tileIndex - 10 - 0.5) * TILE_SIZE;
        } else if (tileIndex == 20) {
            cx = CORNER_SIZE / 2.0;
            cy = CORNER_SIZE / 2.0;
        } else if (tileIndex < 30) {
            cx = CORNER_SIZE + (tileIndex - 20 - 0.5) * TILE_SIZE;
            cy = CORNER_SIZE / 2.0;
        } else if (tileIndex == 30) {
            cx = BOARD_SIZE - CORNER_SIZE / 2.0;
            cy = CORNER_SIZE / 2.0;
        } else {
            cx = BOARD_SIZE - CORNER_SIZE / 2.0;
            cy = CORNER_SIZE + (tileIndex - 30 - 0.5) * TILE_SIZE;
        }

        // Small offset per player so multiple sprites on the same tile remain visible
        double offsetX = ((playerIndex % 2) == 0 ? -10 : 10);
        double offsetY = ((playerIndex / 2) == 0 ? -10 : 10);

        return new double[]{
            cx - (SPRITE_SIZE / 2.0) + offsetX,
            cy - (SPRITE_SIZE / 2.0) + offsetY
        };
    }

    public void refreshUI(boolean animateMovement) {
        Player curr = engine.getCurrentPlayer();
        List<Player> players = engine.getPlayers();
        int currIdx = players.indexOf(curr);

        // 1. Active Player Header & Dice
        activeAvatarHolder.getChildren().setAll(createSpriteNode(currIdx, 36));
        activePlayerLabel.setText(curr.getName() + "'s turn");
        die1Label.setText(String.valueOf(engine.getDice().getDie1()));
        die2Label.setText(String.valueOf(engine.getDice().getDie2()));

        // 2. Current Square Info
        Tile tile = engine.getBoard().getTile(curr.getPosition());
        if (tile instanceof PropertyTile) {
            PropertyTile p = (PropertyTile) tile;
            String ownerStr = p.isOwned() ? p.getOwner().getName() : "Unowned";
            currentTileLabel.setText(p.getName() + "\nPrice: $" + p.getPrice() + " | Rent: $" + p.getRent() + "\nOwner: " + ownerStr);
        } else {
            currentTileLabel.setText(tile.getName());
        }

        // 3. Update Sprites & Left Sidebar Player Boxes
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            Node sprite = playerSprites.get(p);

            if (p.isBankrupt()) {
                sprite.setVisible(false);
            } else {
                sprite.setVisible(true);
                double[] target = calculateSpritePosition(p.getPosition(), i);
                if (animateMovement) {
                    animateSpriteMove(sprite, target[0], target[1]);
                } else {
                    sprite.setLayoutX(target[0]);
                    sprite.setLayoutY(target[1]);
                }
            }

            String status = p.isBankrupt() ? " [BANKRUPT]" : (p.isInJail() ? " [JAIL " + p.getJailTurns() + "/3]" : "");
            playerStatusLabels.get(p).setText(p.getName() + status + " - $" + (int) p.getBalance());
            playerTables.get(p).getItems().setAll(p.getOwnedProperties());

            VBox box = playerBoxes.get(p);
            box.getStyleClass().remove("active-player-box");
            if (p == curr && !p.isBankrupt()) {
                box.getStyleClass().add("active-player-box");
            }
        }

        // 4. Action Buttons State
        boolean over = engine.isGameOver();
        rollBtn.setDisable(over || engine.hasRolled());
        buyBtn.setDisable(over || !engine.canBuyCurrentProperty());
        bailBtn.setDisable(over || !curr.isInJail() || engine.hasRolled() || curr.getBalance() < 50.0);
        tradeBtn.setDisable(over || curr.getOwnedProperties().isEmpty());
        endTurnBtn.setDisable(over || !engine.hasRolled());

        // 5. Game Over Overlay
        if (over) {
            showGameOverOverlay();
        }
    }

    private void showBuyPropertyDialog() {
        Player curr = engine.getCurrentPlayer();
        PropertyTile prop = (PropertyTile) engine.getBoard().getTile(curr.getPosition());

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Buy Property");
        alert.setHeaderText("Purchase " + prop.getName() + "?");
        alert.setContentText("Price: $" + prop.getPrice() + "\nRent: $" + prop.getRent() + "\nYour Cash: $" + (int) curr.getBalance());

        ButtonType buyType = new ButtonType("Buy ($" + prop.getPrice() + ")");
        ButtonType passType = new ButtonType("Pass", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(buyType, passType);

        Optional<ButtonType> res = alert.showAndWait();
        if (res.isPresent() && res.get() == buyType) {
            engine.buyCurrentProperty();
            appendLog(engine.getLastMessage());
            refreshUI(false);
        }
    }

    private void showTradeDialog() {
        Player curr = engine.getCurrentPlayer();
        List<PropertyTile> myProps = curr.getOwnedProperties();
        if (myProps.isEmpty()) return;

        // Only include active players who actually own at least one property
        List<Player> targets = new ArrayList<>();
        for (Player p : engine.getPlayers()) {
            if (p != curr && !p.isBankrupt() && !p.getOwnedProperties().isEmpty()) {
                targets.add(p);
            }
        }

        if (targets.isEmpty()) {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Trade Property");
            info.setHeaderText("No Trade Partners Available");
            info.setContentText("No other active players own any properties to trade.");
            info.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Trade Properties");
        dialog.setHeaderText("Swap a property with another player");

        // 1. Current player's property dropdown
        ComboBox<PropertyTile> myPropBox = new ComboBox<>();
        myPropBox.getItems().addAll(myProps);
        myPropBox.setValue(myProps.get(0));
        stylePropertyComboBox(myPropBox);

        // 2. Target player dropdown
        ComboBox<Player> targetBox = new ComboBox<>();
        targetBox.getItems().addAll(targets);
        targetBox.setValue(targets.get(0));
        targetBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Player item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getOwnedProperties().size() + " props)");
            }
        });
        targetBox.setButtonCell(targetBox.getCellFactory().call(null));

        // 3. Target player's property dropdown (updates dynamically when targetBox changes)
        ComboBox<PropertyTile> theirPropBox = new ComboBox<>();
        theirPropBox.getItems().addAll(targets.get(0).getOwnedProperties());
        theirPropBox.setValue(targets.get(0).getOwnedProperties().get(0));
        stylePropertyComboBox(theirPropBox);

        targetBox.valueProperty().addListener((obs, oldTarget, newTarget) -> {
            if (newTarget != null) {
                theirPropBox.getItems().setAll(newTarget.getOwnedProperties());
                theirPropBox.setValue(newTarget.getOwnedProperties().get(0));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.add(new Label("Your Property:"), 0, 0);
        grid.add(myPropBox, 1, 0);
        grid.add(new Label("Trade With:"), 0, 1);
        grid.add(targetBox, 1, 1);
        grid.add(new Label("Their Property:"), 0, 2);
        grid.add(theirPropBox, 1, 2);

        dialog.getDialogPane().setContent(grid);
        ButtonType confirm = new ButtonType("Confirm Swap", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == confirm) {
            Player target = targetBox.getValue();
            PropertyTile myProp = myPropBox.getValue();
            PropertyTile theirProp = theirPropBox.getValue();

            // Execute both sides of the swap and log each one before lastMessage gets overwritten
            if (engine.tradeProperty(myProp, curr, target)) {
                appendLog(engine.getLastMessage());
            }
            if (engine.tradeProperty(theirProp, target, curr)) {
                appendLog(engine.getLastMessage());
            }

            refreshUI(false);
        }
    }

    private void stylePropertyComboBox(ComboBox<PropertyTile> box) {
        box.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PropertyTile item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " ($" + item.getPrice() + ")");
            }
        });
        box.setButtonCell(box.getCellFactory().call(null));
    }

    private void showGameOverOverlay() {
        Player winner = engine.getWinner();
        winnerLabel.setText(winner != null ? "WINNER: " + winner.getName() : "MATCH ENDED");
        summaryBox.getChildren().clear();
        for (Player p : engine.getPlayers()) {
            String line = p.getName() + " — " + (p.isBankrupt() ? "Bankrupt" : "$" + (int) p.getBalance() + " (" + p.getOwnedProperties().size() + " props)");
            Label lbl = new Label(line);
            lbl.setStyle("-fx-text-fill: white; -fx-font-size: 16;");
            summaryBox.getChildren().add(lbl);
        }
        gameOverOverlay.setVisible(true);
        gameOverOverlay.setManaged(true);
    }

    private void appendLog(String msg) {
        if (msg != null && !msg.isEmpty()) {
            logArea.appendText(msg);
            logArea.setScrollTop(Double.MAX_VALUE);
        }
    }
}