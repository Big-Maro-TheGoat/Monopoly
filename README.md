<div align="center">

# MONOPOLY

**A desktop Monopoly board game built in Java and JavaFX for our Object-Oriented Programming (OOP) course at MIU.**

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/GUI-JavaFX-007396?style=for-the-badge&logo=java&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Windows%20x64-0078D6?style=for-the-badge&logo=windows&logoColor=white)
![IDE](https://img.shields.io/badge/IDE-Apache%20NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)

<br />

### [Download & Play (Windows EXE)](https://github.com/Big-Maro-TheGoat/Monopoly/releases)

</div>

> [!CAUTION]
> **FOR FELLOW STUDENTS: DO NOT COPY THIS REPOSITORY FOR YOUR COURSE PROJECT.**
> Plagiarism checks are enforced on submissions, and copying any part of this code will get you flagged.
>
> Instead, use this only as a reference for ideas and try building your own implementation from scratch. If you get stuck or want help understanding how any of the OOP architecture or JavaFX views work, feel free to reach out to me—I am happy to help.

<div align="center">
  <img src="images/lobby.png" alt="Monopoly Lobby" width="48%" />
  <img src="images/gameplay.png" alt="Monopoly Gameplay" width="48%" />
</div>

---

## Play Directly (No Setup Required)

1. Download **`Monopoly-Windows.zip`** from the **[GitHub Releases page](https://github.com/Big-Maro-TheGoat/Monopoly/releases)**.
2. Extract **all files** into a folder (keep `Monopoly.exe` alongside the `app` and `runtime` folders—Java and JavaFX are already bundled inside).
3. Double-click **`Monopoly.exe`** to launch.

> [!NOTE]
> Because the executable is unsigned, Windows Defender SmartScreen may display *"Windows protected your PC"* on the first launch. Click **More info → Run anyway** to start the game.

---

## Features

- **Classic 40-Tile Monopoly Board:** Complete property purchasing, rent calculation, color-set monopolies, houses/hotels, railroads, utilities, taxes, and corner spaces (GO, Jail, Free Parking, Go To Jail).
- **Chance & Community Chest Cards:** Dynamic card decks affecting player balances, board movement, and jail status.
- **Player Accounts & Persistence:** Built-in lobby account system that saves player profiles and statistics locally in `users.dat`.
- **Interactive Lobby & Credits:** Custom JavaFX lobby with match setup, custom board sprites/tokens, and a team credits modal linking directly to contributors' GitHub profiles.
- **Standalone Windows Bundle:** Packaged via `jpackage` with a custom executable icon and embedded JavaFX runtime so anyone can play without installing Java.

---

## Architecture & OOP Design

This project separates the core Java game engine and data models from the JavaFX user interface:

| Layer / Package | Key Classes | Role in the Game |
| :--- | :--- | :--- |
| **Application Entry** | `Launcher.java`, `MonopolyApp.java` | Launches the JavaFX stage, configures window icons, and manages scene transitions |
| **UI & Lobby Views** | `LobbyView.java`, Board & Modal Views | Renders the interactive 40-tile board, player HUDs, property dialogs, and Credits screen |
| **Core Game Engine** | Game Controller / Turn Manager | Manages dice rolls, turn order, movement, auctions/trades, bankruptcy, and win conditions |
| **Board & Properties** | Tile, Property, Railroad, Utility classes | Models inheritance and polymorphism across purchasable deeds, rent tiers, and special spaces |
| **Persistence** | User / Storage Manager | Serializes and loads player accounts and match records via `users.dat` |

---

## How to Play & Controls

- **Lobby Setup:** Log in or create player profiles in the lobby, choose player tokens, and start a match.
- **On Your Turn:** Click **Roll Dice** to move around the board, buy unowned properties when prompted, or pay rent automatically when landing on another player's tile.
- **Property Management:** Upgrade completed color sets with houses/hotels or mortgage properties when low on cash.
- **Jail Rules:** Roll doubles, pay bail, or use a *Get Out of Jail Free* card to leave Jail.

---

## Build from Source (Apache NetBeans)

Want to explore, modify, or package the code yourself? Clone the repository and open it in NetBeans:

1. Clone the repository:
   ```bash
   git clone https://github.com/Big-Maro-TheGoat/Monopoly.git
   ```
2. Open **Apache NetBeans** → **File → Open Project** and select the cloned `Monopoly` folder.
3. Ensure your project uses a **Full JDK (Java 17+ with JavaFX bundled)**, such as Liberica Full JDK or Azul Zulu FX, under **Project Properties → Libraries**.
4. Set the Main Class to `mono.ui.Launcher` under **Project Properties → Run** and press **`F6`** to run.

> [!TIP]
> To rebuild the standalone `.exe` with the custom icon, run **Clean and Build (`Shift + F11`)** in NetBeans and execute `jpackage` pointing `--input` to `dist` and `--icon` to `packaging\icon.ico`.

---

## Project Structure

```text
├── src/
│   ├── mono/             # Core game logic, board models, player accounts & JavaFX UI
│   │   └── ui/           # Launcher.java, MonopolyApp.java, LobbyView.java & game views
│   └── sprites/          # Board graphics, player tokens, cards & icon.png
├── images/
│   ├── lobby.png         # Lobby screenshot for README
│   └── gameplay.png      # Gameplay screenshot for README
├── packaging/
│   └── icon.ico          # Multi-resolution Windows executable icon
├── nbproject/            # NetBeans project configuration
├── build.xml             # Ant build script
└── README.md
```

---

## Team

| Member | GitHub | Contribution |
| :--- | :--- | :--- |
| **Marwan** | [@Big-Maro-TheGoat](https://github.com/Big-Maro-TheGoat) | Team Lead, Game Engine & Core Logic, Packaging & Integration |
| **Nour** | [@Noureldin007](https://github.com/Noureldin007) | Board JavaFX UI & Animations |
| **Ali** | [@NulllTone](https://github.com/NulllTone) | Board, Tiles & Trading |
| **Ismail** | [@ismail-boomtakh](https://github.com/ismail-boomtakh) | User Accounts & Lobby View |
