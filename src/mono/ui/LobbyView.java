package mono.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import mono.GameEngine;
import mono.Player;
import mono.User;
import mono.UserManager;

public class LobbyView {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 6;

    private final UserManager userManager;
    private final Consumer<GameEngine> onGameStarted;
    private final BorderPane root;
    private final ObservableList<Player> lobbyPlayers;

    private Label statusLabel;
    private Button startGameButton;
    private ListView<Player> playerListView;

    public LobbyView() {
        this(new UserManager(), null);
    }

    public LobbyView(Consumer<GameEngine> onGameStarted) {
        this(new UserManager(), onGameStarted);
    }

    public LobbyView(UserManager userManager, Consumer<GameEngine> onGameStarted) {
        this.userManager = (userManager != null) ? userManager : new UserManager();
        this.onGameStarted = onGameStarted;
        this.lobbyPlayers = FXCollections.observableArrayList();
        this.root = buildUI();
        updateLobbyControls();
    }

    public Parent getView() {
        return root;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    private BorderPane buildUI() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #1E272E;");

        Label titleLabel = new Label("MONOPOLY LOBBY");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #F5F6FA;");

        Label subtitleLabel = new Label("Log in, create an account, or add a guest (" + MIN_PLAYERS + "–" + MAX_PLAYERS + " players)");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #DCDDE1;");

        VBox headerBox = new VBox(4, titleLabel, subtitleLabel);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(0, 0, 16, 0));
        layout.setTop(headerBox);

        HBox centerContent = new HBox(20);
        centerContent.setAlignment(Pos.CENTER);

        VBox leftPanel = createAuthPanel();
        VBox rightPanel = createRosterPanel();
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        centerContent.getChildren().addAll(leftPanel, rightPanel);
        layout.setCenter(centerContent);

        statusLabel = new Label("Add at least " + MIN_PLAYERS + " players to start the match.");
        statusLabel.setStyle("-fx-text-fill: #FBC531; -fx-font-size: 13px;");

        startGameButton = new Button("START MONOPOLY GAME");
        startGameButton.setPrefHeight(42);
        startGameButton.setPrefWidth(260);
        startGameButton.setStyle(
            "-fx-background-color: #44BD32; -fx-text-fill: white; -fx-font-size: 15px; " +
            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        startGameButton.setOnAction(e -> handleStartGame());

        VBox footerBox = new VBox(10, statusLabel, startGameButton);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(16, 0, 0, 0));
        layout.setBottom(footerBox);

        return layout;
    }

    private VBox createAuthPanel() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(16));
        container.setStyle("-fx-background-color: #2F3640; -fx-background-radius: 8;");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab loginTab = new Tab("Login", buildLoginForm());
        Tab registerTab = new Tab("Create Account", buildRegisterForm());
        Tab guestTab = new Tab("Quick Guest", buildGuestForm());
        Tab manageTab = new Tab("Manage Users", buildManageUsersForm());

        tabPane.getTabs().addAll(loginTab, registerTab, guestTab, manageTab);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        container.getChildren().add(tabPane);
        return container;
    }

    private VBox buildLoginForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        Label heading = new Label("Login Existing User");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        TextField idField = new TextField();
        idField.setPromptText("User ID");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");

        Button loginBtn = new Button("Login & Join Lobby");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #0097E6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        loginBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || email.isEmpty()) {
                setStatus("Please enter both User ID and Email.", true);
                return;
            }

            User user = userManager.login(id, email);
            if (user == null) {
                setStatus("Invalid ID or Email. Check credentials or create an account.", true);
                return;
            }

            if (addUserToLobby(user)) {
                idField.clear();
                emailField.clear();
            }
        });

        box.getChildren().addAll(heading, new LabelStyled("User ID:"), idField, new LabelStyled("Email:"), emailField, loginBtn);
        return box;
    }

    private VBox buildRegisterForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        Label heading = new Label("Register New User");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        TextField idField = new TextField();
        idField.setPromptText("Unique User ID (e.g., U101)");

        TextField nameField = new TextField();
        nameField.setPromptText("Display Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");

        Button registerBtn = new Button("Create Account & Join Lobby");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setStyle("-fx-background-color: #44BD32; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        registerBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                setStatus("All fields (ID, Name, Email) are required to register.", true);
                return;
            }

            if (id.contains(",") || name.contains(",") || email.contains(",")) {
                setStatus("Fields cannot contain commas.", true);
                return;
            }

            if (id.toUpperCase().startsWith("GUEST_")) {
                setStatus("User ID cannot start with 'GUEST_'.", true);
                return;
            }

            if (userManager.findUserById(id) != null) {
                setStatus("User ID '" + id + "' is already taken.", true);
                return;
            }

            User newUser = new User(id, name, email);
            if (userManager.addUser(newUser)) {
                setStatus("Account created for " + name + "!", false);
                if (addUserToLobby(newUser)) {
                    idField.clear();
                    nameField.clear();
                    emailField.clear();
                }
            } else {
                setStatus("Failed to save new user to file.", true);
            }
        });

        box.getChildren().addAll(
            heading,
            new LabelStyled("User ID:"), idField,
            new LabelStyled("Display Name:"), nameField,
            new LabelStyled("Email:"), emailField,
            registerBtn
        );
        return box;
    }

    private VBox buildGuestForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        Label heading = new Label("Add Guest Player");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label note = new Label("Guest accounts are temporary and not saved to users.csv.");
        note.setStyle("-fx-text-fill: #A4B0BE; -fx-font-size: 12px;");
        note.setWrapText(true);

        TextField guestNameField = new TextField();
        guestNameField.setPromptText("Guest Name");

        Button addGuestBtn = new Button("Add Guest to Lobby");
        addGuestBtn.setMaxWidth(Double.MAX_VALUE);
        addGuestBtn.setStyle("-fx-background-color: #8C7AE6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        addGuestBtn.setOnAction(e -> {
            String name = guestNameField.getText().trim();
            if (name.isEmpty()) {
                setStatus("Enter a name for the guest player.", true);
                return;
            }
            if (lobbyPlayers.size() >= MAX_PLAYERS) {
                setStatus("Lobby is full (Max " + MAX_PLAYERS + " players).", true);
                return;
            }
            for (Player p : lobbyPlayers) {
                if (p.getName().equalsIgnoreCase(name)) {
                    setStatus("A player named '" + name + "' is already in the lobby.", true);
                    return;
                }
            }

            Player guest = createPlayer(name, null);
            lobbyPlayers.add(guest);
            guestNameField.clear();
            updateLobbyControls();
            setStatus("Guest '" + name + "' joined the lobby.", false);
        });

        box.getChildren().addAll(heading, note, new LabelStyled("Guest Name:"), guestNameField, addGuestBtn);
        return box;
    }

    private VBox buildManageUsersForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        Label heading = new Label("Edit or Delete Saved User");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<User> userSelector = new ComboBox<>();
        userSelector.setMaxWidth(Double.MAX_VALUE);
        userSelector.setPromptText("Select a registered user...");

        Runnable refreshUsers = () -> userSelector.setItems(FXCollections.observableArrayList(userManager.getUsers()));
        refreshUsers.run();
        userSelector.setOnShowing(e -> refreshUsers.run());

        TextField newNameField = new TextField();
        newNameField.setPromptText("New Display Name (optional)");

        TextField newEmailField = new TextField();
        newEmailField.setPromptText("New Email (optional)");

        userSelector.setOnAction(e -> {
            User selected = userSelector.getValue();
            if (selected != null) {
                newNameField.setText(selected.getName());
                newEmailField.setText(selected.getEmail());
            }
        });

        Button updateBtn = new Button("Update User");
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setStyle("-fx-background-color: #E1B12C; -fx-text-fill: #1E272E; -fx-font-weight: bold; -fx-cursor: hand;");
        updateBtn.setOnAction(e -> {
            User selected = userSelector.getValue();
            if (selected == null) {
                setStatus("Select a user first.", true);
                return;
            }
            if (userManager.editUser(selected.getId(), newNameField.getText(), newEmailField.getText())) {
                refreshUsers.run();
                playerListView.refresh();
                setStatus("Updated user '" + selected.getId() + "'.", false);
            } else {
                setStatus("Failed to update user.", true);
            }
        });

        Button deleteBtn = new Button("Delete User");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setStyle("-fx-background-color: #E84118; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> {
            User selected = userSelector.getValue();
            if (selected == null) {
                setStatus("Select a user to delete.", true);
                return;
            }
            lobbyPlayers.removeIf(p -> p.getUserProfile() != null && p.getUserProfile().getId().equalsIgnoreCase(selected.getId()));
            if (userManager.deleteUser(selected.getId())) {
                refreshUsers.run();
                newNameField.clear();
                newEmailField.clear();
                updateLobbyControls();
                setStatus("Deleted user '" + selected.getId() + "'.", false);
            } else {
                setStatus("Could not delete user.", true);
            }
        });

        box.getChildren().addAll(
            heading,
            new LabelStyled("Select User:"), userSelector,
            new LabelStyled("Name:"), newNameField,
            new LabelStyled("Email:"), newEmailField,
            updateBtn, deleteBtn
        );
        return box;
    }

    private VBox createRosterPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #2F3640; -fx-background-radius: 8;");

        Label rosterHeader = new Label("Active Lobby Players");
        rosterHeader.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        playerListView = new ListView<>(lobbyPlayers);
        playerListView.setPlaceholder(new Label("No players in lobby yet."));
        VBox.setVgrow(playerListView, Priority.ALWAYS);

        playerListView.setCellFactory(list -> new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    User profile = player.getUserProfile();
                    boolean isRegistered = (profile != null && !profile.getId().startsWith("GUEST_"));
                    String tag = isRegistered
                        ? "[ID: " + profile.getId() + " | Wins: " + profile.getWins() + "/" + profile.getGamesPlayed() + "]"
                        : "[Guest]";
                    setText((getIndex() + 1) + ". " + player.getName() + "  " + tag + "  ($" + (int) player.getBalance() + ")");
                }
            }
        });

        Button removeBtn = new Button("Remove Selected Player");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setStyle("-fx-background-color: #C23616; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        removeBtn.setOnAction(e -> {
            Player selected = playerListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                lobbyPlayers.remove(selected);
                updateLobbyControls();
                setStatus("Removed " + selected.getName() + " from lobby.", false);
            } else {
                setStatus("Select a player from the list to remove.", true);
            }
        });

        panel.getChildren().addAll(rosterHeader, new Separator(), playerListView, removeBtn);
        return panel;
    }

    private boolean addUserToLobby(User user) {
        if (lobbyPlayers.size() >= MAX_PLAYERS) {
            setStatus("Lobby is full (Max " + MAX_PLAYERS + " players).", true);
            return false;
        }

        for (Player p : lobbyPlayers) {
            if (p.getUserProfile() != null && p.getUserProfile().getId().equalsIgnoreCase(user.getId())) {
                setStatus(user.getName() + " (ID: " + user.getId() + ") is already in the lobby.", true);
                return false;
            }
        }

        Player player = createPlayer(user.getName(), user);
        lobbyPlayers.add(player);
        updateLobbyControls();
        setStatus(user.getName() + " logged in and joined the lobby!", false);
        return true;
    }

    private Player createPlayer(String name, User userProfile) {
        User effectiveUser = (userProfile != null)
            ? userProfile
            : new User("GUEST_" + (lobbyPlayers.size() + 1), name, "");
        return new Player(effectiveUser);
    }

    private void handleStartGame() {
        if (lobbyPlayers.size() < MIN_PLAYERS) {
            setStatus("Need at least " + MIN_PLAYERS + " players to start.", true);
            return;
        }

        GameEngine engine = new GameEngine(new ArrayList<>(lobbyPlayers), userManager);
        if (onGameStarted != null) {
            onGameStarted.accept(engine);
        } else {
            setStatus("GameEngine created with " + engine.getPlayers().size() + " players! First turn: " + engine.getCurrentPlayer().getName(), false);
        }
    }

    private void updateLobbyControls() {
        boolean canStart = lobbyPlayers.size() >= MIN_PLAYERS && lobbyPlayers.size() <= MAX_PLAYERS;
        startGameButton.setDisable(!canStart);
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError
            ? "-fx-text-fill: #FF6B6B; -fx-font-size: 13px; -fx-font-weight: bold;"
            : "-fx-text-fill: #4CD137; -fx-font-size: 13px; -fx-font-weight: bold;"
        );
    }

    private static class LabelStyled extends Label {
        LabelStyled(String text) {
            super(text);
            setStyle("-fx-text-fill: #DCDDE1; -fx-font-size: 12px;");
        }
    }

    public static void main(String[] args) {
        Application.launch(LobbyLauncher.class, args);
    }

    public static class LobbyLauncher extends Application {
        @Override
        public void start(Stage primaryStage) {
            LobbyView lobby = new LobbyView();
            Scene scene = new Scene(lobby.getView(), 900, 600);
            primaryStage.setTitle("Monopoly Lobby");
            primaryStage.setScene(scene);
            primaryStage.show();
        }
    }
}