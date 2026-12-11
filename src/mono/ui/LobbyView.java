package mono.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import mono.GameEngine;
import mono.Player;
import mono.User;
import mono.UserManager;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LobbyView extends BorderPane {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 4;

    private static final String[] SPRITE_PATHS = {
        "/sprites/player1.png",
        "/sprites/player2.png",
        "/sprites/player3.png",
        "/sprites/player4.png"
    };

    private static final String[] FALLBACK_COLORS = {
        "#EA2227", "#1D4ED8", "#2A9D8F", "#E9A825"
    };

    private final UserManager userManager;
    private final Consumer<GameEngine> onGameStarted;
    private final List<Player> lobbyPlayers = new ArrayList<>();
    private int guestCounter = 1;

    // Mode toggle & form container
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final StackPane formHolder = new StackPane();

    // Roster slots & footer
    private final VBox rosterSlotsBox = new VBox(10);
    private final Label statusLabel = new Label();
    private final Button startGameBtn = new Button("START GAME");

    public LobbyView() {
        this(new UserManager(), null);
    }

    public LobbyView(Consumer<GameEngine> onGameStarted) {
        this(new UserManager(), onGameStarted);
    }

    public LobbyView(UserManager userManager, Consumer<GameEngine> onGameStarted) {
        this.userManager = (userManager != null) ? userManager : new UserManager();
        this.onGameStarted = onGameStarted;

        var cssUrl = getClass().getResource("Styles.css");
        if (cssUrl != null) {
            this.getStylesheets().add(cssUrl.toExternalForm());
        }

        this.setPadding(new Insets(20));
        this.setTop(buildTopBanner());
        this.setCenter(buildMainContent());
        this.setBottom(buildFooter());

        refreshRoster();
        setStatus("Add " + MIN_PLAYERS + " to " + MAX_PLAYERS + " players to begin.", false);
    }

    public Parent getView() {
        return this;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    private VBox buildTopBanner() {
        Label title = new Label("MONOPOLY");
        title.setStyle(
            "-fx-background-color: #EA2227; -fx-text-fill: white; -fx-font-size: 32; " +
            "-fx-padding: 6 28 6 28; -fx-border-color: black; -fx-border-width: 3;"
        );

        Label subtitle = new Label("PLAYER LOBBY (" + MIN_PLAYERS + "-" + MAX_PLAYERS + " PLAYERS)");
        subtitle.setId("heading3");

        VBox banner = new VBox(6, title, subtitle);
        banner.setAlignment(Pos.CENTER);
        banner.setPadding(new Insets(0, 0, 16, 0));
        return banner;
    }

    private HBox buildMainContent() {
        VBox leftCard = buildJoinCard();
        VBox rightCard = buildRosterCard();

        HBox.setHgrow(leftCard, Priority.ALWAYS);
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        HBox center = new HBox(20, leftCard, rightCard);
        center.setAlignment(Pos.CENTER);
        return center;
    }

    private VBox buildJoinCard() {
        VBox card = styleCard(new VBox(12));
        card.setPrefWidth(400);

        Label cardTitle = new Label("ADD PLAYER");
        cardTitle.setId("heading3");

        // Mode selector buttons
        ToggleButton loginModeBtn = createModeButton("LOGIN", true);
        ToggleButton registerModeBtn = createModeButton("NEW ACCOUNT", false);
        ToggleButton guestModeBtn = createModeButton("GUEST", false);

        HBox modeBar = new HBox(8, loginModeBtn, registerModeBtn, guestModeBtn);
        modeBar.setAlignment(Pos.CENTER);

        VBox loginForm = buildLoginForm();
        VBox registerForm = buildRegisterForm();
        VBox guestForm = buildGuestForm();

        formHolder.getChildren().setAll(loginForm);
        VBox.setVgrow(formHolder, Priority.ALWAYS);

        loginModeBtn.setOnAction(e -> {
            loginModeBtn.setSelected(true);
            formHolder.getChildren().setAll(loginForm);
        });
        registerModeBtn.setOnAction(e -> {
            registerModeBtn.setSelected(true);
            formHolder.getChildren().setAll(registerForm);
        });
        guestModeBtn.setOnAction(e -> {
            guestModeBtn.setSelected(true);
            formHolder.getChildren().setAll(guestForm);
        });

        Button manageAccountsBtn = new Button("MANAGE SAVED ACCOUNTS");
        manageAccountsBtn.setMaxWidth(Double.MAX_VALUE);
        manageAccountsBtn.setStyle(
            "-fx-background-color: #B8D8BE; -fx-text-fill: black; -fx-font-size: 12; " +
            "-fx-border-color: black; -fx-border-width: 2;"
        );
        manageAccountsBtn.setOnAction(e -> showManageAccountsDialog());

        card.getChildren().addAll(cardTitle, modeBar, formHolder, manageAccountsBtn);
        return card;
    }

    private ToggleButton createModeButton(String text, boolean selected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(modeGroup);
        btn.setSelected(selected);
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        updateModeButtonStyle(btn);
        btn.selectedProperty().addListener((obs, was, isNow) -> updateModeButtonStyle(btn));
        return btn;
    }

    private void updateModeButtonStyle(ToggleButton btn) {
        if (btn.isSelected()) {
            btn.setStyle(
                "-fx-background-color: #EA2227; -fx-text-fill: white; -fx-font-size: 12; " +
                "-fx-border-color: black; -fx-border-width: 2; -fx-cursor: hand;"
            );
        } else {
            btn.setStyle(
                "-fx-background-color: #CDE6D0; -fx-text-fill: black; -fx-font-size: 12; " +
                "-fx-border-color: black; -fx-border-width: 2; -fx-cursor: hand;"
            );
        }
    }

    private VBox buildLoginForm() {
        TextField idField = createCleanInput("User ID (e.g., 2)");
        TextField emailField = createCleanInput("Email Address");

        Button joinBtn = new Button("JOIN LOBBY");
        joinBtn.setMaxWidth(Double.MAX_VALUE);
        joinBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String email = emailField.getText().trim();
            if (id.isEmpty() || email.isEmpty()) {
                setStatus("Enter both User ID and Email.", true);
                return;
            }
            User user = userManager.login(id, email);
            if (user == null) {
                setStatus("Invalid ID or Email.", true);
                return;
            }
            if (addUserToLobby(user)) {
                idField.clear();
                emailField.clear();
            }
        });

        VBox box = new VBox(10, createFieldLabel("USER ID"), idField, createFieldLabel("EMAIL"), emailField, joinBtn);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }

    private VBox buildRegisterForm() {
        TextField idField = createCleanInput("New User ID (e.g., U101)");
        TextField nameField = createCleanInput("Display Name");
        TextField emailField = createCleanInput("Email Address");

        Button registerBtn = new Button("CREATE & JOIN");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                setStatus("Fill in ID, Name, and Email.", true);
                return;
            }
            if (id.contains(",") || name.contains(",") || email.contains(",")) {
                setStatus("Commas are not allowed.", true);
                return;
            }
            if (id.toUpperCase().startsWith("GUEST_")) {
                setStatus("ID cannot start with GUEST_.", true);
                return;
            }
            if (userManager.findUserById(id) != null) {
                setStatus("User ID '" + id + "' already exists.", true);
                return;
            }

            User newUser = new User(id, name, email);
            if (userManager.addUser(newUser)) {
                if (addUserToLobby(newUser)) {
                    idField.clear();
                    nameField.clear();
                    emailField.clear();
                }
            } else {
                setStatus("Could not save account to users.csv.", true);
            }
        });

        VBox box = new VBox(8,
            createFieldLabel("USER ID"), idField,
            createFieldLabel("DISPLAY NAME"), nameField,
            createFieldLabel("EMAIL"), emailField,
            registerBtn
        );
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }

    private VBox buildGuestForm() {
        Label hint = new Label("Play a quick match without saving stats to users.csv.");
        hint.setStyle("-fx-font-family: Arial; -fx-font-size: 13; -fx-text-fill: #222222;");
        hint.setWrapText(true);

        TextField guestField = createCleanInput("Guest Name");

        Button addGuestBtn = new Button("ADD GUEST");
        addGuestBtn.setMaxWidth(Double.MAX_VALUE);
        addGuestBtn.setOnAction(e -> {
            String name = guestField.getText().trim();
            if (name.isEmpty()) {
                setStatus("Enter a guest name.", true);
                return;
            }
            if (lobbyPlayers.size() >= MAX_PLAYERS) {
                setStatus("Lobby is full (" + MAX_PLAYERS + " players max).", true);
                return;
            }
            for (Player p : lobbyPlayers) {
                if (p.getName().equalsIgnoreCase(name)) {
                    setStatus("'" + name + "' is already in the lobby.", true);
                    return;
                }
            }

            User guestUser = new User("GUEST_" + (guestCounter++), name, "");
            lobbyPlayers.add(new Player(guestUser));
            guestField.clear();
            refreshRoster();
            setStatus("Guest '" + name + "' joined the lobby.", false);
        });

        VBox box = new VBox(10, hint, createFieldLabel("GUEST NAME"), guestField, addGuestBtn);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }

    private VBox buildRosterCard() {
        VBox card = styleCard(new VBox(12));
        card.setPrefWidth(420);

        Label cardTitle = new Label("PLAYER LINEUP");
        cardTitle.setId("heading3");

        VBox.setVgrow(rosterSlotsBox, Priority.ALWAYS);
        card.getChildren().addAll(cardTitle, rosterSlotsBox);
        return card;
    }

    private void refreshRoster() {
        rosterSlotsBox.getChildren().clear();

        for (int i = 0; i < MAX_PLAYERS; i++) {
            HBox slotRow = new HBox(12);
            slotRow.setAlignment(Pos.CENTER_LEFT);
            slotRow.setPadding(new Insets(10, 12, 10, 12));
            slotRow.setPrefHeight(62);

            Node token = createTokenNode(i, 32);

            if (i < lobbyPlayers.size()) {
                Player p = lobbyPlayers.get(i);
                User profile = p.getUserProfile();
                boolean isGuest = (profile == null || profile.getId().startsWith("GUEST_"));

                Label nameLbl = new Label(p.getName());
                nameLbl.setStyle("-fx-font-size: 15; -fx-text-fill: black;");

                String detailText = isGuest
                    ? "Guest Player  •  $1500"
                    : "ID: " + profile.getId() + "  •  Wins: " + profile.getWins() + "/" + profile.getGamesPlayed();
                Label detailLbl = new Label(detailText);
                detailLbl.setStyle("-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #2B2B2B;");

                VBox infoBox = new VBox(2, nameLbl, detailLbl);
                HBox.setHgrow(infoBox, Priority.ALWAYS);

                Button removeBtn = new Button("X");
                removeBtn.setStyle(
                    "-fx-background-color: #EA2227; -fx-text-fill: white; -fx-font-size: 12; " +
                    "-fx-padding: 3 8 3 8; -fx-border-color: black; -fx-border-width: 2;"
                );
                final int indexToRemove = i;
                removeBtn.setOnAction(e -> {
                    Player removed = lobbyPlayers.remove(indexToRemove);
                    refreshRoster();
                    setStatus("Removed " + removed.getName() + ".", false);
                });

                slotRow.setStyle(
                    "-fx-background-color: #B8D8BE; -fx-border-color: black; " +
                    "-fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;"
                );
                slotRow.getChildren().addAll(token, infoBox, removeBtn);
            } else {
                token.setOpacity(0.35);
                Label emptyLbl = new Label("Player " + (i + 1) + " — Open Slot");
                emptyLbl.setStyle("-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #555555;");

                slotRow.setStyle(
                    "-fx-background-color: #CDE6D0; -fx-border-color: #666666; " +
                    "-fx-border-style: dashed; -fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;"
                );
                slotRow.getChildren().addAll(token, emptyLbl);
            }

            rosterSlotsBox.getChildren().add(slotRow);
        }

        startGameBtn.setDisable(lobbyPlayers.size() < MIN_PLAYERS || lobbyPlayers.size() > MAX_PLAYERS);
    }

    private VBox buildFooter() {
        statusLabel.setStyle("-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14;");

        startGameBtn.setPrefWidth(260);
        startGameBtn.setPrefHeight(44);
        startGameBtn.setOnAction(e -> handleStartGame());

        VBox footer = new VBox(10, statusLabel, startGameBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(16, 0, 0, 0));
        return footer;
    }

    private boolean addUserToLobby(User user) {
        if (lobbyPlayers.size() >= MAX_PLAYERS) {
            setStatus("Lobby is full (" + MAX_PLAYERS + " players max).", true);
            return false;
        }
        for (Player p : lobbyPlayers) {
            if (p.getUserProfile() != null && p.getUserProfile().getId().equalsIgnoreCase(user.getId())) {
                setStatus(user.getName() + " is already in the lobby.", true);
                return false;
            }
        }
        lobbyPlayers.add(new Player(user));
        refreshRoster();
        setStatus(user.getName() + " joined the lobby!", false);
        return true;
    }

    private void handleStartGame() {
        if (lobbyPlayers.size() < MIN_PLAYERS) {
            setStatus("Need at least " + MIN_PLAYERS + " players to start.", true);
            return;
        }
        GameEngine engine = new GameEngine(new ArrayList<>(lobbyPlayers), userManager);
        if (onGameStarted != null) {
            onGameStarted.accept(engine);
        }
    }

    private void showManageAccountsDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Manage Saved Accounts");
        dialog.setHeaderText("Edit or delete registered users");

        ComboBox<User> userBox = new ComboBox<>(FXCollections.observableArrayList(userManager.getUsers()));
        userBox.setMaxWidth(Double.MAX_VALUE);
        userBox.setPromptText("Choose a user...");

        TextField nameField = createCleanInput("Display Name");
        TextField emailField = createCleanInput("Email");

        userBox.setOnAction(e -> {
            User u = userBox.getValue();
            if (u != null) {
                nameField.setText(u.getName());
                emailField.setText(u.getEmail());
            }
        });

        Button saveBtn = new Button("Save Changes");
        saveBtn.setOnAction(e -> {
            User u = userBox.getValue();
            if (u == null) return;
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            if (newName.contains(",") || newEmail.contains(",")) {
                setStatus("Commas are not allowed.", true);
                return;
            }
            if (userManager.editUser(u.getId(), newName, newEmail)) {
                userBox.setItems(FXCollections.observableArrayList(userManager.getUsers()));
                refreshRoster();
                setStatus("Updated account " + u.getId() + ".", false);
            }
        });

        Button deleteBtn = new Button("Delete Account");
        deleteBtn.setOnAction(e -> {
            User u = userBox.getValue();
            if (u == null) return;
            lobbyPlayers.removeIf(p -> p.getUserProfile() != null && p.getUserProfile().getId().equalsIgnoreCase(u.getId()));
            if (userManager.deleteUser(u.getId())) {
                userBox.setItems(FXCollections.observableArrayList(userManager.getUsers()));
                nameField.clear();
                emailField.clear();
                refreshRoster();
                setStatus("Deleted account " + u.getId() + ".", false);
            }
        });

        HBox actions = new HBox(10, saveBtn, deleteBtn);
        VBox content = new VBox(10, new Label("Select User:"), userBox, new Label("Name:"), nameField, new Label("Email:"), emailField, actions);
        content.setPadding(new Insets(12));
        content.setPrefWidth(340);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private Node createTokenNode(int index, double size) {
        String path = SPRITE_PATHS[index % SPRITE_PATHS.length];
        InputStream stream = getClass().getResourceAsStream(path);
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

    private VBox styleCard(VBox box) {
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: #E4F2E6; -fx-border-color: black; " +
            "-fx-border-width: 3; -fx-background-radius: 8; -fx-border-radius: 8;"
        );
        return box;
    }

    private TextField createCleanInput(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-font-family: Arial; -fx-font-size: 14; -fx-background-color: white; " +
            "-fx-border-color: black; -fx-border-width: 2; -fx-padding: 6;"
        );
        return tf;
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 12; -fx-text-fill: black;");
        return lbl;
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setTextFill(isError ? Color.web("#EA2227") : Color.BLACK);
    }
}