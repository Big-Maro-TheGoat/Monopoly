package mono.ui;

import javafx.animation.*;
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
import javafx.scene.shape.Rectangle;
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

    // Board, Sprites & Animation State
    private final Pane boardPane;
    private final Map<Player, Node> playerSprites = new HashMap<>();
    private final Map<Player, Integer> displayedPositions = new HashMap<>();
    private final Random animRng = new Random();
    private boolean isAnimating = false;
    private boolean gameOverPlayed = false;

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
    private final Button muteBtn = new Button("SFX: ON");
    private final Button buildBtn = new Button("BUILD HOUSE / HOTEL");
    private final Label rentMultiplierLabel = new Label("RENT: 1x (0/2 GO)");
    private int lastDisplayedMultiplier = 1;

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
            SoundManager.play(SoundManager.SoundEffect.CLICK);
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
            displayedPositions.put(p, p.getPosition());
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

        TableColumn<PropertyTile, String> buildCol = new TableColumn<>("Lvl");
        buildCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBuildingLabel()));

        table.getColumns().addAll(nameCol, priceCol, rentCol, colorCol, buildCol);
        return table;
    }

    private VBox buildRightSidebar() {
        muteBtn.setStyle("-fx-font-size: 11; -fx-padding: 4 10 4 10; -fx-background-color: #B8D8BE; -fx-text-fill: black;");
        muteBtn.setOnAction(e -> {
            SoundManager.toggleMute();
            muteBtn.setText(SoundManager.isMuted() ? "SFX: OFF" : "SFX: ON");
            if (!SoundManager.isMuted()) {
                SoundManager.play(SoundManager.SoundEffect.CLICK);
            }
        });
        rentMultiplierLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 5 10 5 10; "
             + "-fx-background-color: #B8D8BE; -fx-text-fill: black; -fx-border-color: black; -fx-border-width: 1.5; -fx-background-radius: 4; -fx-border-radius: 4;");
     HBox topBar = new HBox(8, muteBtn, rentMultiplierLabel);
     topBar.setAlignment(Pos.CENTER);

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

for (Button btn : Arrays.asList(rollBtn, buyBtn, buildBtn, bailBtn, tradeBtn, endTurnBtn)) {
          btn.setMaxWidth(Double.MAX_VALUE);
      }

        VBox buttonsBox = new VBox(10, rollBtn, buyBtn, buildBtn, bailBtn, tradeBtn, endTurnBtn);
        buttonsBox.setAlignment(Pos.CENTER);

        VBox right = new VBox(12, topBar, turnHeader, diceTitle, diceBox, squareTitle, currentTileLabel, buttonsBox, logArea);
        right.setAlignment(Pos.TOP_CENTER);
        right.setPadding(new Insets(16));
        right.setPrefWidth(300);
        return right;
    }

    private void wireButtonActions() {
        rollBtn.setOnAction(e -> {
            if (isAnimating) return;

            Player roller = engine.getCurrentPlayer();
            int startPos = displayedPositions.getOrDefault(roller, roller.getPosition());
            Map<Player, Double> beforeBalances = snapshotBalances();
            boolean wasInJail = roller.isInJail();

            isAnimating = true;
            updateButtonStates();

            SoundManager.play(SoundManager.SoundEffect.DICE_ROLL);
            engine.rollAndMove();
            appendLog(engine.getLastMessage());

            int diceSteps = engine.getDice().getDie1() + engine.getDice().getDie2();
            int finalPos = roller.getPosition();
            boolean stayedInJail = wasInJail && roller.isInJail();

            animateDice(() -> {
                animateTileByTileMove(roller, startPos, diceSteps, finalPos, stayedInJail, () -> {
                    isAnimating = false;
                    pulseLandingTile(finalPos);
                    showBalanceChanges(beforeBalances);

                    if (!wasInJail && roller.isInJail()) {
                        SoundManager.play(SoundManager.SoundEffect.JAIL);
                    } else if (roller.getBalance() != beforeBalances.get(roller)) {
                        SoundManager.play(SoundManager.SoundEffect.CASH);
                    }

                    refreshUI(false);

                    if (!engine.isGameOver() && engine.canBuyCurrentProperty()) {
                        showBuyPropertyDialog();
                    }
                });
            });
        });

        buyBtn.setOnAction(e -> {
            
            if (!isAnimating && engine.canBuyCurrentProperty()) {
                Player curr = engine.getCurrentPlayer();
                double before = curr.getBalance();
                engine.buyCurrentProperty();
                SoundManager.play(SoundManager.SoundEffect.BUY);
                showFloatingCash(curr, curr.getBalance() - before);
                appendLog(engine.getLastMessage());
                refreshUI(false);
            }
        });
        
        buildBtn.setOnAction(e -> {
            if (!isAnimating) showBuildDialog();
        });
        
        bailBtn.setOnAction(e -> {
            if (isAnimating) return;
            Player curr = engine.getCurrentPlayer();
            double before = curr.getBalance();
            engine.payJailBail();
            SoundManager.play(SoundManager.SoundEffect.CASH);
            showFloatingCash(curr, curr.getBalance() - before);
            appendLog(engine.getLastMessage());
            refreshUI(false);
        });

        tradeBtn.setOnAction(e -> {
            if (!isAnimating) showTradeDialog();
        });

        endTurnBtn.setOnAction(e -> {
            if (isAnimating) return;
            SoundManager.play(SoundManager.SoundEffect.CLICK);
            engine.endTurn();
            appendLog(engine.getLastMessage());
            refreshUI(false);
        });
    }

    private void animateDice(Runnable onFinished) {
        RotateTransition spin = new RotateTransition(Duration.millis(360), diceBox);
        spin.setByAngle(360);

        Timeline flicker = new Timeline(new KeyFrame(Duration.millis(50), e -> {
            die1Label.setText(String.valueOf(animRng.nextInt(6) + 1));
            die2Label.setText(String.valueOf(animRng.nextInt(6) + 1));
        }));
        flicker.setCycleCount(7);

        ParallelTransition rollAnim = new ParallelTransition(spin, flicker);
        rollAnim.setOnFinished(e -> {
            die1Label.setText(String.valueOf(engine.getDice().getDie1()));
            die2Label.setText(String.valueOf(engine.getDice().getDie2()));
            if (onFinished != null) onFinished.run();
        });
        rollAnim.play();
    }

    private void animateTileByTileMove(Player player, int startPos, int diceSteps, int finalPos, boolean stayedInJail, Runnable onFinished) {
        Node sprite = playerSprites.get(player);
        int playerIdx = engine.getPlayers().indexOf(player);

        // Player failed to roll out of jail: skip board movement
        if (stayedInJail) {
            if (onFinished != null) onFinished.run();
            return;
        }

        SequentialTransition sequence = new SequentialTransition();
        int walkedPos = startPos;

        // Hop square-by-square around the perimeter
        for (int step = 1; step <= diceSteps; step++) {
            walkedPos = (startPos + step) % 40;
            final int stepTile = walkedPos;
            double[] coords = calculateSpritePosition(stepTile, playerIdx);

            Timeline stepMove = new Timeline(
                new KeyFrame(Duration.millis(115),
                    new KeyValue(sprite.layoutXProperty(), coords[0], Interpolator.EASE_BOTH),
                    new KeyValue(sprite.layoutYProperty(), coords[1], Interpolator.EASE_BOTH)
                )
            );

            ScaleTransition bounce = new ScaleTransition(Duration.millis(58), sprite);
            bounce.setFromX(1.0);
            bounce.setFromY(1.0);
            bounce.setToX(1.22);
            bounce.setToY(1.22);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(2);

            ParallelTransition singleHop = new ParallelTransition(stepMove, bounce);
            singleHop.setOnFinished(e -> {
                displayedPositions.put(player, stepTile);
                SoundManager.play(SoundManager.SoundEffect.STEP);
            });
            sequence.getChildren().add(singleHop);
        }

        // If sent to Jail after landing (Go To Jail or Chance card), slide straight to Jail
        if (walkedPos != finalPos) {
            double[] jailCoords = calculateSpritePosition(finalPos, playerIdx);
            Timeline toJail = new Timeline(
                new KeyFrame(Duration.millis(320),
                    new KeyValue(sprite.layoutXProperty(), jailCoords[0], Interpolator.EASE_IN),
                    new KeyValue(sprite.layoutYProperty(), jailCoords[1], Interpolator.EASE_IN)
                )
            );
            toJail.setOnFinished(e -> displayedPositions.put(player, finalPos));
            sequence.getChildren().add(toJail);
        }

        sequence.setOnFinished(e -> {
            sprite.setScaleX(1.0);
            sprite.setScaleY(1.0);
            displayedPositions.put(player, finalPos);
            if (onFinished != null) onFinished.run();
        });
        sequence.play();
    }

    private void pulseLandingTile(int tileIndex) {
        double[] center = calculateTileCenter(tileIndex);
        double boxSize = (tileIndex % 10 == 0) ? CORNER_SIZE - 8 : TILE_SIZE - 4;

        Rectangle highlight = new Rectangle(boxSize, boxSize);
        highlight.setFill(Color.web("#FBC531", 0.30));
        highlight.setStroke(Color.web("#EA2227"));
        highlight.setStrokeWidth(3);
        highlight.setArcWidth(8);
        highlight.setArcHeight(8);
        highlight.setMouseTransparent(true);
        highlight.setLayoutX(center[0] - boxSize / 2.0);
        highlight.setLayoutY(center[1] - boxSize / 2.0);

        boardPane.getChildren().add(1, highlight); // Above board image, below player tokens

        FadeTransition fade = new FadeTransition(Duration.millis(650), highlight);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> boardPane.getChildren().remove(highlight));
        fade.play();
    }

    private Map<Player, Double> snapshotBalances() {
        Map<Player, Double> map = new HashMap<>();
        for (Player p : engine.getPlayers()) {
            map.put(p, p.getBalance());
        }
        return map;
    }

    private void showBalanceChanges(Map<Player, Double> beforeBalances) {
        for (Player p : engine.getPlayers()) {
            double diff = p.getBalance() - beforeBalances.getOrDefault(p, p.getBalance());
            if (diff != 0) {
                showFloatingCash(p, diff);
            }
        }
    }

    private void showFloatingCash(Player player, double diff) {
        if (diff == 0) return;
        Node sprite = playerSprites.get(player);
        if (sprite == null) return;

        boolean positive = diff > 0;
        Label popup = new Label((positive ? "+$" : "-$") + (int) Math.abs(diff));
        popup.setMouseTransparent(true);
        popup.setStyle(
            "-fx-background-color: " + (positive ? "#2A9D8F" : "#EA2227") + "; " +
            "-fx-text-fill: white; -fx-font-size: 13; -fx-padding: 3 7 3 7; " +
            "-fx-border-color: black; -fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;"
        );
        popup.setLayoutX(sprite.getLayoutX() - 6);
        popup.setLayoutY(sprite.getLayoutY() - 22);
        boardPane.getChildren().add(popup);

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(1100), popup);
        floatUp.setByY(-40);

        FadeTransition fade = new FadeTransition(Duration.millis(1100), popup);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ParallelTransition anim = new ParallelTransition(floatUp, fade);
        anim.setOnFinished(e -> boardPane.getChildren().remove(popup));
        anim.play();
    }

    private double[] calculateTileCenter(int tileIndex) {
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
        return new double[]{cx, cy};
    }

    private double[] calculateSpritePosition(int tileIndex, int playerIndex) {
        double[] center = calculateTileCenter(tileIndex);
        double offsetX = ((playerIndex % 2) == 0 ? -10 : 10);
        double offsetY = ((playerIndex / 2) == 0 ? -10 : 10);

        return new double[]{
            center[0] - (SPRITE_SIZE / 2.0) + offsetX,
            center[1] - (SPRITE_SIZE / 2.0) + offsetY
        };
    }

    
    private void updateRentMultiplierBadge() {
        int mult = engine.getRentMultiplier();
        int progress = engine.getGoPassCount() % 2;
        rentMultiplierLabel.setText("RENT: " + mult + "x (" + progress + "/2 GO)");

        String bg = (mult >= 4) ? "#EA2227" : (mult == 2 ? "#FBC531" : "#B8D8BE");
        String fg = (mult >= 4) ? "white" : "black";
        rentMultiplierLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 5 10 5 10; "
                + "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; "
                + "-fx-border-color: black; -fx-border-width: 1.5; -fx-background-radius: 4; -fx-border-radius: 4;");

        if (mult > lastDisplayedMultiplier) {
            lastDisplayedMultiplier = mult;
            ScaleTransition pulse = new ScaleTransition(Duration.millis(180), rentMultiplierLabel);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.28);
            pulse.setToY(1.28);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(4);
            pulse.play();
        }
    }
    
    private void updateButtonStates() {
        Player curr = engine.getCurrentPlayer();
        boolean over = engine.isGameOver();
        rollBtn.setDisable(isAnimating || over || engine.hasRolled());
        buyBtn.setDisable(isAnimating || over || !engine.canBuyCurrentProperty());
        buildBtn.setDisable(isAnimating || over || engine.getBuildableProperties(curr).isEmpty());
        bailBtn.setDisable(isAnimating || over || !curr.isInJail() || engine.hasRolled() || curr.getBalance() < 50.0);
        tradeBtn.setDisable(isAnimating || over);
        endTurnBtn.setDisable(isAnimating || over || !engine.hasRolled());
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
                sprite.setLayoutX(target[0]);
                sprite.setLayoutY(target[1]);
                displayedPositions.put(p, p.getPosition());
            }

            String status = p.isBankrupt() ? " [BANKRUPT]" : (p.isInJail() ? " [JAIL " + p.getJailTurns() + "/3]" : "");
            playerStatusLabels.get(p).setText(p.getName() + status + " - $" + (int) p.getBalance());
            playerTables.get(p).getItems().setAll(p.getOwnedProperties());
            playerTables.get(p).refresh();

            VBox box = playerBoxes.get(p);
            box.getStyleClass().remove("active-player-box");
            if (p == curr && !p.isBankrupt()) {
                box.getStyleClass().add("active-player-box");
            }
        }
        updateRentMultiplierBadge();
        // 4. Action Buttons State
        updateButtonStates();

        // 5. Game Over Overlay
        if (engine.isGameOver()) {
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
            double before = curr.getBalance();
            engine.buyCurrentProperty();
            SoundManager.play(SoundManager.SoundEffect.BUY);
            showFloatingCash(curr, curr.getBalance() - before);
            appendLog(engine.getLastMessage());
            refreshUI(false);
        }
    }
    
private void showBuildDialog() {
        Player curr = engine.getCurrentPlayer();
        List<PropertyTile> buildable = engine.getBuildableProperties(curr);
        if (buildable.isEmpty()) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Build Houses & Hotels");
        dialog.setHeaderText("Select a monopoly property to upgrade");

        ComboBox<PropertyTile> propBox = new ComboBox<>();
        propBox.getItems().addAll(buildable);
        propBox.setValue(buildable.get(0));
        propBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PropertyTile item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String nextUpgrade = (item.getHouses() == 4) ? "HOTEL" : "House #" + (item.getHouses() + 1);
                    setText(item.getName() + " [" + item.getBuildingLabel() + " -> " + nextUpgrade + " | Cost: $" + item.getHouseCost() + "]");
                }
            }
        });
        propBox.setButtonCell(propBox.getCellFactory().call(null));

        VBox content = new VBox(10, new Label("Eligible Properties (Full Color Set Owned):"), propBox);
        content.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(content);

        ButtonType buildType = new ButtonType("Build Upgrade", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(buildType, ButtonType.CANCEL);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == buildType) {
            PropertyTile chosen = propBox.getValue();
            double before = curr.getBalance();
            if (engine.buildOnProperty(chosen)) {
                SoundManager.play(SoundManager.SoundEffect.BUILD);
                showFloatingCash(curr, curr.getBalance() - before);
                appendLog(engine.getLastMessage());
                refreshUI(false);
            }
        }
    }


private void showTradeDialog() {
        Player curr = engine.getCurrentPlayer();

        List<Player> targets = new ArrayList<>();
        for (Player p : engine.getPlayers()) {
            if (p != curr && !p.isBankrupt()) {
                targets.add(p);
            }
        }

        if (targets.isEmpty()) {
            showInfoAlert("Trade", "No Trade Partners Available", "There are no other active players to trade with.");
            return;
        }

        List<PropertyTile> myTradeable = engine.getTradeableProperties(curr);
        boolean iHaveLockedProps = myTradeable.size() < curr.getOwnedProperties().size();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Trade & Negotiations");
        dialog.setHeaderText("Build a Property + Cash Deal");

        // 1. Target player selector
        ComboBox<Player> targetBox = new ComboBox<>();
        targetBox.getItems().addAll(targets);
        targetBox.setValue(targets.get(0));
        targetBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Player item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    int tradeableCount = engine.getTradeableProperties(item).size();
                    setText(item.getName() + " ($" + (int) item.getBalance() + " | " + tradeableCount + " tradeable)");
                }
            }
        });
        targetBox.setButtonCell(targetBox.getCellFactory().call(null));

        // 2. Your offer controls (Property + Cash)
        ComboBox<PropertyTile> myPropBox = new ComboBox<>();
        myPropBox.getItems().add(null); // Allows Cash-Only offers
        myPropBox.getItems().addAll(myTradeable);
        myPropBox.setValue(myTradeable.isEmpty() ? null : myTradeable.get(0));
        styleTradePropertyComboBox(myPropBox);

        TextField myCashField = new TextField("0");
        myCashField.setPromptText("0");
        myCashField.setPrefWidth(100);

        // 3. Their offer controls (Property + Cash)
        ComboBox<PropertyTile> theirPropBox = new ComboBox<>();
        styleTradePropertyComboBox(theirPropBox);

        TextField theirCashField = new TextField("0");
        theirCashField.setPromptText("0");
        theirCashField.setPrefWidth(100);

        Label lockNoticeLabel = new Label();
        lockNoticeLabel.setStyle("-fx-text-fill: #B00020; -fx-font-size: 11;");
        lockNoticeLabel.setWrapText(true);

        Label monopolyAlertLabel = new Label();
        monopolyAlertLabel.setStyle("-fx-text-fill: #1B4332; -fx-font-weight: bold; -fx-font-size: 12;");
        monopolyAlertLabel.setWrapText(true);

        Runnable refreshTargetDropdown = () -> {
            Player t = targetBox.getValue();
            List<PropertyTile> theirTradeable = engine.getTradeableProperties(t);
            theirPropBox.getItems().clear();
            theirPropBox.getItems().add(null);
            theirPropBox.getItems().addAll(theirTradeable);
            theirPropBox.setValue(theirTradeable.isEmpty() ? null : theirTradeable.get(0));

            boolean theyHaveLocked = theirTradeable.size() < t.getOwnedProperties().size();
            if (iHaveLockedProps || theyHaveLocked) {
                lockNoticeLabel.setText("Note: Properties with houses/hotels (or in a built color set) are locked from trading.");
            } else {
                lockNoticeLabel.setText("");
            }
        };

        Runnable updateMonopolyHint = () -> {
            Player t = targetBox.getValue();
            PropertyTile p1Offer = myPropBox.getValue();
            PropertyTile p2Offer = theirPropBox.getValue();
            List<String> hints = new ArrayList<>();

            if (p2Offer != null && wouldCompleteColorSet(curr, p2Offer, p1Offer)) {
                hints.add("★ Completes " + p2Offer.getColor() + " set for " + curr.getName() + "!");
            }
            if (p1Offer != null && wouldCompleteColorSet(t, p1Offer, p2Offer)) {
                hints.add("★ Completes " + p1Offer.getColor() + " set for " + t.getName() + "!");
            }
            monopolyAlertLabel.setText(String.join("\n", hints));
        };

        targetBox.valueProperty().addListener((obs, o, n) -> {
            refreshTargetDropdown.run();
            updateMonopolyHint.run();
        });
        myPropBox.valueProperty().addListener((obs, o, n) -> updateMonopolyHint.run());
        theirPropBox.valueProperty().addListener((obs, o, n) -> updateMonopolyHint.run());

        refreshTargetDropdown.run();
        updateMonopolyHint.run();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.add(new Label("Trade With:"), 0, 0);
        grid.add(targetBox, 1, 0);
        grid.add(new Label("Your Property:"), 0, 1);
        grid.add(myPropBox, 1, 1);
        grid.add(new Label("Your Cash Offer ($):"), 0, 2);
        grid.add(myCashField, 1, 2);
        grid.add(new Label("Their Property:"), 0, 3);
        grid.add(theirPropBox, 1, 3);
        grid.add(new Label("Cash Requested ($):"), 0, 4);
        grid.add(theirCashField, 1, 4);
        grid.add(monopolyAlertLabel, 0, 5, 2, 1);
        grid.add(lockNoticeLabel, 0, 6, 2, 1);

        dialog.getDialogPane().setContent(grid);
        ButtonType sendOfferBtn = new ButtonType("Propose Deal", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(sendOfferBtn, ButtonType.CANCEL);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == sendOfferBtn) {
            Player target = targetBox.getValue();
            PropertyTile myProp = myPropBox.getValue();
            PropertyTile theirProp = theirPropBox.getValue();

            double myCash, theirCash;
            try {
                myCash = Double.parseDouble(myCashField.getText().trim());
                theirCash = Double.parseDouble(theirCashField.getText().trim());
            } catch (NumberFormatException ex) {
                showInfoAlert("Invalid Cash", "Invalid Cash Amount", "Please enter valid whole numbers for cash offers.");
                return;
            }

            if (myProp == null && theirProp == null) {
                showInfoAlert("Invalid Trade", "No Property Selected", "At least one side must offer a property.");
                return;
            }
            if (myCash < 0 || theirCash < 0 || curr.getBalance() < myCash || target.getBalance() < theirCash) {
                showInfoAlert("Invalid Trade", "Insufficient Funds", "One of the players does not have enough cash for this offer.");
                return;
            }

            // Second-player Accept / Decline confirmation dialog
            Alert confirmOffer = new Alert(Alert.AlertType.CONFIRMATION);
            confirmOffer.setTitle("Incoming Trade Offer");
            confirmOffer.setHeaderText(target.getName() + ", do you accept " + curr.getName() + "'s offer?");

            String giveDesc = (myProp != null ? myProp.getName() : "")
                    + (myProp != null && myCash > 0 ? " + " : "")
                    + (myCash > 0 ? "$" + (int) myCash : (myProp == null ? "Nothing" : ""));
            String getDesc = (theirProp != null ? theirProp.getName() : "")
                    + (theirProp != null && theirCash > 0 ? " + " : "")
                    + (theirCash > 0 ? "$" + (int) theirCash : (theirProp == null ? "Nothing" : ""));

            String summary = curr.getName() + " gives: " + giveDesc + "\n"
                    + target.getName() + " gives: " + getDesc;
            if (!monopolyAlertLabel.getText().isEmpty()) {
                summary += "\n\n" + monopolyAlertLabel.getText();
            }
            confirmOffer.setContentText(summary);

            ButtonType acceptType = new ButtonType("Accept Deal");
            ButtonType declineType = new ButtonType("Decline", ButtonBar.ButtonData.CANCEL_CLOSE);
            confirmOffer.getButtonTypes().setAll(acceptType, declineType);

            Optional<ButtonType> decision = confirmOffer.showAndWait();
            if (decision.isPresent() && decision.get() == acceptType) {
                double p1Before = curr.getBalance();
                double p2Before = target.getBalance();

                if (engine.executeTrade(curr, myProp, myCash, target, theirProp, theirCash)) {
                    SoundManager.play(SoundManager.SoundEffect.CASH);
                    showFloatingCash(curr, curr.getBalance() - p1Before);
                    showFloatingCash(target, target.getBalance() - p2Before);
                    appendLog(engine.getLastMessage());
                    refreshUI(false);
                } else {
                    showInfoAlert("Trade Blocked", "Trade Could Not Be Completed", engine.getLastMessage());
                }
            } else {
                SoundManager.play(SoundManager.SoundEffect.CLICK);
                appendLog(target.getName() + " declined " + curr.getName() + "'s trade offer.\n");
            }
        }
    }

    private boolean wouldCompleteColorSet(Player receiver, PropertyTile incoming, PropertyTile outgoing) {
        if (incoming == null || !incoming.getColor().isBuildable()) return false;
        ColorGroup color = incoming.getColor();
        List<PropertyTile> group = engine.getBoard().getPropertiesByColor(color);
        for (PropertyTile tile : group) {
            if (tile.equals(incoming)) continue;
            if (tile.equals(outgoing)) return false;
            if (tile.getOwner() == null || !tile.getOwner().equals(receiver)) {
                return false;
            }
        }
        return true;
    }

    private void styleTradePropertyComboBox(ComboBox<PropertyTile> box) {
        box.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PropertyTile item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("None (Cash Only)");
                } else {
                    setText(item.getName() + " [" + item.getColor() + " | $" + item.getPrice() + "]");
                }
            }
        });
        box.setButtonCell(box.getCellFactory().call(null));
    }

    private void showInfoAlert(String title, String header, String content) {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle(title);
        info.setHeaderText(header);
        info.setContentText(content);
        info.showAndWait();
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

        if (!gameOverPlayed) {
            gameOverPlayed = true;
            SoundManager.play(SoundManager.SoundEffect.WIN);
            gameOverOverlay.setScaleX(0.75);
            gameOverOverlay.setScaleY(0.75);
            ScaleTransition pop = new ScaleTransition(Duration.millis(280), gameOverOverlay);
            pop.setToX(1.0);
            pop.setToY(1.0);
            pop.setInterpolator(Interpolator.EASE_OUT);
            pop.play();
        }
    }

    private void appendLog(String msg) {
        if (msg != null && !msg.isEmpty()) {
            logArea.appendText(msg);
            logArea.setScrollTop(Double.MAX_VALUE);
        }
    }
}