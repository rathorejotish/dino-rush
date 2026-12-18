# dino-rush
A Chrome-style T-Rex runner. No external libraries or image files — everything is drawn in code.

## Files
| File | Purpose |
|---|---|
| `Main.java` | Opens the window |
| `GamePanel.java` | Game loop, drawing, input, scoring, high score |
| `Dino.java` | Player: jumping, ducking, animation |
| `Obstacle.java` | Cacti and birds |
| `run.sh` / `run.bat` | Compile + run (Linux/Mac / Windows) |
| `build-jar.sh`, `manifest.txt` | Optional: build `DinoGame.jar` |

## Requirements
JDK 8 or newer (`javac -version` to check).

## Run
- Windows: double-click `run.bat`
- Linux/macOS: `./run.sh`
- Manual: `mkdir out && javac -d out *.java && java -cp out Main`

## Controls
- **SPACE / UP** – start, jump, restart
- **DOWN** – duck (in the air = fast fall)
- **R** – restart after game over
- **ESC** – quit

Speed increases over time, birds appear after 300 points, and the screen switches to night mode every 700 points. The high score is saved in `highscore.txt`.

## PROJECT INFO
 DINO RUSH GAME  

## MADE BY
JOTISH 2K26/CSM/47
