# Rush Hour: Two-Player Edition

A Java command-line game and board editor. A **human** (hero car **A**) plays against a **machine** (hero car **B**) on an N x M grid of sliding vehicles. The machine picks a random legal move each turn. Boards can be edited, saved to a local **SQLite** database, and loaded from text files. Every game is logged.

---

## Table of contents
1. [Features](#features)
2. [Game rules](#game-rules)
3. [Requirements](#requirements)
4. [How to run](#how-to-run)
5. [Quick start: play your first game](#quick-start-play-your-first-game)
6. [Command reference](#command-reference)
7. [Level file format](#level-file-format)
8. [Project structure](#project-structure)
9. [Architecture and design patterns](#architecture-and-design-patterns)
10. [Database](#database)
11. [Logging](#logging)
12. [Testing](#testing)
13. [Documentation and reports](#documentation-and-reports)
14. [Design decisions](#design-decisions)
15. [Troubleshooting](#troubleshooting)

---

## Features
- Board of any size from 1x1 up to 26x26 (default: 6 rows x 12 columns).
- Board **editor**: create a board, add and remove vehicles, show the board.
- **Save and load boards** in a local SQLite database (save, load, list, delete).
- Load a level from a **text file** (`.txt`). If the file is missing or invalid, a **hard-coded default board** is used.
- **Game mode**: human vs. random machine, human moves first.
- Long slides (any number of free cells in one move).
- Hero cars can be horizontal or vertical, on different rows or columns, each with its own exit.
- **Logging** of every game to `rushhour.log`.
- JavaDoc on every class and method.
- Unit tests for all game logic (JUnit 5).

## Game rules
- The board has **N rows** and **M columns**. Columns are letters (`a`, `b`, `c`, ...) and rows are numbers (`1` is the top row).
- Vehicles have a **length** (usually 2 or 3) and a fixed **orientation**: horizontal (slides left/right) or vertical (slides up/down). They never rotate.
- There are two **hero cars**:
  - **A** belongs to the human and leaves through its exit (by default the **right** edge).
  - **B** belongs to the machine and leaves through its exit (by default the **left** edge).
- **The human moves first**, then the players alternate.
- On your turn you may pick **any** vehicle (your hero, the opponent's hero, or any obstacle) and slide it along its axis by **one or more** free cells.
- Vehicles cannot jump over others, overlap, or leave the grid, except a hero car that slides out through its own exit.
- A player **wins** when their hero car slides completely out of the grid through its exit. If the opponent's hero car is pushed out through its exit, the opponent wins.
- **Draw:** if no vehicle can move at all, the game ends in a draw.
- **Machine:** generates every board reachable in one turn and picks one uniformly at random.

## Requirements
- **JDK 17 or newer**
- **Maven 3.8+** (bundled with IntelliJ IDEA)
- Internet access the first time, so Maven can download the libraries (SQLite driver and JUnit).

## How to run

### In IntelliJ IDEA
1. **File -> Open**, select the project's `pom.xml`, choose **Open as Project**.
2. Wait until Maven finishes importing.
3. Open `src/main/java/rushhour/Main.java` and click the green **Run** arrow next to `main`.
4. Click inside the **Run** window and type commands there.

### With Maven (terminal)
```bash
mvn compile exec:java                                   # start the game
mvn compile exec:java -Dexec.args="levels/level1.txt"   # start with a level file
mvn test                                                # run all tests
mvn javadoc:javadoc                                     # generate developer documentation
```

## Quick start: play your first game
Start the program. You are in the **editor** (prompt `>`). Type `show` to see the board:

```
    a b c d e f g h i j k l
 1  . . . . C . . . . . . H
 2  . . . . C . . E . . . H
 3  A A . . C . . E . G . .
 4  . . . D . . . E . G B B
 5  . . . D . . . . . . . .
 6  F F . . . . . . . . . .
```

Type `play` to start the game, then try:

```
move C down 3        # clear C out of A's row
move E down 2
move G down 2
move A right out     # slide your hero car out and win
```

The machine moves randomly between your moves, so the board may look different. If you are stuck, type `moves` to list every legal move. Illegal input is refused with a message and changes nothing.

## Command reference

### Editor commands
| Command | Description |
|---|---|
| `help` | list the commands |
| `show` | print the current board |
| `new <rows> <cols>` | create an empty board (max 26 x 26) |
| `default` | load the built-in 6 x 12 board |
| `add <id> <pos> <len> <H\|V> <A\|B\|N> [exit]` | add a vehicle |
| `remove <id>` | remove a vehicle |
| `loadfile <path>` / `savefile <path>` | read / write a level text file |
| `save <name>` | save the board in the database |
| `load <name>` | load a board from the database |
| `list` | list saved boards |
| `delete <name>` | delete a saved board |
| `play` | start a game on this board |
| `quit` | leave the program |

**`add` examples**
```
add C e1 3 V N      # neutral vertical car, length 3, top cell e1
add A a3 2 H A      # hero car A, horizontal, exit right (default)
add B k4 2 H B      # hero car B, horizontal, exit left (default)
add B a1 2 H B right  # hero B with an explicit exit
```
`<pos>` is the **top-left cell** of the vehicle (vertical cars extend downward, horizontal cars extend to the right).

### Game commands
| Command | Description |
|---|---|
| `move <id> <left\|right\|up\|down> <steps>` | slide a vehicle, e.g. `move C down 2` |
| `move <hero> <exit direction> out` | slide a hero car out of the grid, e.g. `move A right out` |
| `moves` | list all legal moves |
| `show` | print the board |
| `help` | list the game commands |
| `quit` | abandon the game |

## Level file format
Plain text. Lines starting with `#` and empty lines are ignored.

```
SIZE <rows> <cols>
CAR <id> <position> <length> <H|V> <NEUTRAL|HERO_A|HERO_B> [exit LEFT|RIGHT|UP|DOWN]
```

Example (`levels/level1.txt`):
```
SIZE 6 12
CAR A a3 2 H HERO_A RIGHT
CAR B k4 2 H HERO_B LEFT
CAR C e1 3 V NEUTRAL
CAR D d4 2 V NEUTRAL
CAR E h2 3 V NEUTRAL
CAR F a6 2 H NEUTRAL
CAR G j3 2 V NEUTRAL
CAR H l1 2 V NEUTRAL
```
If the exit is omitted, hero A defaults to right/down and hero B to left/up, depending on orientation. A file that is missing, invalid, or lacks a hero car is ignored and the default board is used.

## Project structure
```
rushhour-two-player
 |- pom.xml                      Maven build file and dependencies
 |- levels/level1.txt            example level
 |- src/main/java/rushhour
 |   |- Main.java                program entry point
 |   |- model/                   board and ALL game rules
 |   |   |- Board.java           grid, legal moves, move execution, winner
 |   |   |- Vehicle.java         one vehicle (immutable record)
 |   |   |- Move.java            vehicle id + signed number of steps
 |   |   |- Cell.java            one square (row, col)
 |   |   |- Coordinates.java     converts "c3" <-> Cell
 |   |   |- Direction.java       LEFT, RIGHT, UP, DOWN
 |   |   |- Orientation.java     HORIZONTAL, VERTICAL
 |   |   '- Role.java            NEUTRAL, HERO_A, HERO_B
 |   |- game/                    one running game
 |   |   |- Game.java            turns, winner, move counter, logging
 |   |   |- MoveStrategy.java    interface: how the machine picks a move
 |   |   '- RandomMoveStrategy.java   uniform random machine
 |   |- io/BoardFactory.java     default board, level file reading and writing
 |   |- db/                      SQLite persistence
 |   |   |- BoardRepository.java        interface (save, load, list, delete)
 |   |   |- SqliteBoardRepository.java  JDBC implementation
 |   |   '- DatabaseException.java      unchecked wrapper for SQL errors
 |   |- ui/                      command-line interface
 |   |   |- ConsoleApp.java      editor and game loops
 |   |   '- MoveParser.java      "A right 2" <-> Move
 |   '- util/LogSetup.java        log file configuration
 '- src/test/java/rushhour        JUnit 5 tests for every package
```

**Dependency direction:** `ui -> game -> model`. The `model` package knows nothing about the console, files or the database, so the rules can be tested without any input or output.

## Architecture and design patterns
| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `MoveStrategy` (interface) and `RandomMoveStrategy` | The machine's way of choosing a move is replaceable. `Game` never changes if a smarter machine is added. |
| **Repository** | `BoardRepository` (interface) and `SqliteBoardRepository` | The rest of the program saves and loads boards without knowing SQL is used. Tests use an in-memory database. |
| **Factory** | `BoardFactory` | One place that knows how to build boards (default or from file). |

Other design choices: `Vehicle`, `Move` and `Cell` are **immutable** records. Moving a vehicle creates a new `Vehicle`, which makes copying boards safe.

### How one turn works
```
you type "move C down 2"
  -> ConsoleApp reads the line
  -> MoveParser builds Move('C', +2)
  -> Game.humanMove checks that the game is running and it is your turn
  -> Board.applyMove checks that the move is legal and updates the board
  -> Game logs the move and asks Board.getWinner()
  -> machine's turn: RandomMoveStrategy picks a legal move at random
```

## Database
A local SQLite file `rushhour.db` is created in the working directory on first start.

```sql
boards   (id INTEGER PK AUTOINCREMENT, name TEXT UNIQUE, num_rows INTEGER, num_cols INTEGER)
vehicles (board_id, vehicle_id, row_idx, col_idx, vlength, orientation, role, exit_dir,
          PRIMARY KEY (board_id, vehicle_id))
```
- One row in `boards` per saved board, one row in `vehicles` per car (linked by `board_id`).
- Saving runs in a **transaction** (all rows saved or none) and replaces a board with the same name.
- All SQL uses `PreparedStatement` placeholders.

Inspect it with any SQLite viewer, for example:
```sql
SELECT * FROM boards;
SELECT * FROM vehicles WHERE board_id = 1;
```

## Logging
Standard `java.util.logging`, written to **`rushhour.log`** (new lines are appended). Logged events:
- game start and every human and machine move (with move number)
- game over and the winner, or an abandoned game
- rejected inputs
- database saves, loads and deletes
- level files that could not be used

Example:
```
2026-12-13 14:03:11 INFO    rushhour.game.Game - Human move #1: C:+3
2026-12-13 14:03:11 INFO    rushhour.game.Game - Machine move #2: B:-1
```

## Testing
```bash
mvn test
```
JUnit 5 tests cover the business logic:

| Test class | What it checks |
|---|---|
| `VehicleTest` | cells, moving, invalid vehicles |
| `EnumsAndCoordinatesTest` | parsing, directions, defaults, `a1` <-> cell |
| `BoardTest` | placing, overlap, bounds, free steps, blocking, long slides, exits in all four directions, winner, copy, state space |
| `GameTest` | human starts, turn order, illegal moves, both players winning, draw, random full games |
| `RandomMoveStrategyTest` | always legal, uniform distribution, repeatable with a seed |
| `BoardFactoryTest` | default board, file parsing, errors, round trip, fallback |
| `SqliteBoardRepositoryTest` | save, load, overwrite, list, delete, persistence |
| `MoveParserTest` | text <-> move |
| `ConsoleAppTest` | scripted editor and game sessions |

Reports: `target/surefire-reports/` after `mvn test`. In IntelliJ, right-click `src/test/java` -> **Run All Tests with Coverage** for a coverage report.

## Documentation and reports
| What | How |
|---|---|
| Developer docs (JavaDoc) | `mvn javadoc:javadoc`, then open `target/site/apidocs/index.html` |
| Test report | `mvn test` (files in `target/surefire-reports/`), HTML: `mvn surefire-report:report` |
| Game log | `rushhour.log` |
| Database content | open `rushhour.db` with a SQLite viewer |

## Design decisions
- **Exit move:** a hero car can leave only when the whole path to its exit is empty. Then one extra legal move takes it completely off the grid.
- **Pushing the opponent's hero out:** any vehicle may be moved by either player. If the opponent's hero leaves through its exit, the opponent wins.
- **Draw rule:** if no vehicle can move, the game ends in a draw instead of hanging.
- **Machine:** each legal move produces exactly one distinct board, so choosing a move uniformly equals choosing a reachable state uniformly.
- **Size limit 26 x 26** because columns are single letters.

## Troubleshooting
| Problem | Fix |
|---|---|
| `record`, `switch` errors or red code | set the project SDK and language level to **17 or newer** (File -> Project Structure) |
| "cannot find symbol" everywhere | reload Maven (circular arrows in the Maven tool window) |
| Typing in the Run window does nothing | click inside the Run window first |
| Maven cannot download libraries | check your internet connection or proxy |
| `Error: ... overlaps another vehicle` | the cells are taken; `show` the board and pick a free spot |
| `Not allowed: Illegal move` | not enough free cells in that direction; use `moves` to see legal moves |
| Level file ignored | it is missing or invalid; see `rushhour.log` for the reason, the default board is used |

## Git workflow
```bash
git init
git add .
git commit -m "Describe what you changed"
git remote add origin <repository-url>
git push -u origin main
```
`.gitignore` keeps `target/`, `*.db`, `*.log` and IDE files out of the repository.
