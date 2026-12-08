# Jujutsu Kaisen Battle Game

A console battle game where you create a sorcerer, answer Jujutsu Kaisen trivia to build your stats, and fight a randomly selected cursed enemy.

- `main/` – the game (current version)
- `test/` – JUnit tests
- `version-1/` – the earlier versions of the game
- `out/` - Class outputs

## Requirements

- Java 8 or later to play
- A terminal or console that supports text input
- To run the tests: a JUnit console launcher jar (see [Running the Tests](#running-the-tests))

## Start the Game

Open a terminal in the project folder and run:

```powershell
cd main
javac *.java
java MainGameVer2
```

The game is interactive, so enter text and press **Enter** when prompted. To quit at any time, close the input (Ctrl+D on macOS/Linux, Ctrl+Z then Enter on Windows) and the game exits cleanly.

## How to Play

1. **Enter your sorcerer name.**
   - Your name cannot be blank.
   - The name stays with you when you choose to play another round.

2. **Receive a random sorcerer grade.**
   - Your grade is randomly selected from Grade 1 through Grade 4.
   - Higher grades provide stronger one-use special powers.

3. **Answer three trivia questions.**
   - The questions and their order are randomly selected.
   - The first question sets Attack, the second sets Defense, and the third sets Speed.
   - Each question offers options A, B, and C.
   - You have a 5-second reading period before the 15-second timer begins.
   - Answers entered during the 5-second reading period are ignored.
   - A wrong answer or a timeout sets the stat to 20.
   - A correct answer sets the stat to between 20 and 90: the more of the 15 seconds you have left, the higher it is.
   - Every fighter begins with 100 HP.

4. **Fight a random boss.**
   - Possible bosses and their stats:

     | Boss | Attack | Defense | Speed |
     | --- | --- | --- | --- |
     | Sukuna | 75 | 79 | 82 |
     | Mahito | 55 | 46 | 60 |
     | Jogo | 46 | 53 | 55 |
     | Junpei | 15 | 20 | 30 |
     | Toji | 65 | 75 | 88 |
     | Hanami | 70 | 82 | 71 |

   - The fighter with the higher Speed stat attacks first, then you take turns.
   - If Speed stats are equal, the first attacker is chosen randomly.

## Battle Commands

During your turn, enter one of these numbers:

| Choice | Command | Effect |
| --- | --- | --- |
| `1` | Attack | Uses your Attack stat and deals a basic weapon attack |
| `2` | Defend | Uses your Defense stat and restores 10 HP; HP cannot exceed 100 |
| `3` | Speed attack | Uses your Speed stat for a fast attack |
| `4` | Special power | Deals fixed damage and can only be used once per battle |

Once the special power has been used, option 4 is no longer shown and entering `4` is rejected: enter `1`, `2`, or `3` only. Any invalid entry is rejected and you are asked again.

## Special Grades and Powers

| Grade | Special power | Damage |
| --- | --- | --- |
| Grade 1 | Black Flash | 40 |
| Grade 2 | Divine Dogs | 35 |
| Grade 3 | Straw Doll Technique | 30 |
| Grade 4 | Wooden Staff | 25 |

## Damage and Stats

- **Attack damage:** 40% of your Attack stat
- **Speed damage:** 30% of your Speed stat
- **Defense damage:** 30% of your Defense stat plus 10% of your current HP
- **Minimum damage:** 1 HP
- **Trivia score range:** 20 to 90 points per stat

The boss picks Attack, Defense, or Speed at random each turn. Only the player restores HP when defending. A Defend is especially useful when your HP is low because it deals defense-based damage and restores HP.

## Ending the Battle

- Defeat the boss by reducing its HP to 0.
- The game ends immediately if your HP reaches 0, so the knocked-out side never gets a reply turn.
- Both fighters' HP is displayed after every turn, including the final one.
- After the result, enter `Yes` (or `Y`) to play another round or `No` (or `N`) to exit. Any other answer asks again.

The game will keep your sorcerer name, but each new round rolls a new grade, trivia stats, and boss.

## How the Code Is Organised

| File | Responsibility |
| --- | --- |
| `main/MainGameVer2.java` | Starts the game and handles everything the player sees and types: prompts, trivia, pauses. Also holds the question bank, boss stats, special powers and the timed-input helpers |
| `main/Fighter.java` | One fighter: name, stats, HP and the one-use special power. HP only changes through `takeDamage` and `heal`, so it always stays between 0 and 100 |
| `main/BattleEngine.java` | The fight rules: who goes first, legal moves, damage, healing, knockouts. It also contains `TurnController` with two subclasses: `HumanTurnController` asks the player, `ComputerTurnController` picks randomly. The engine calls `chooseMove()` the same way for both |

## Running the Tests

The tests use JUnit 5 style annotations (`@Test` and `Assertions`), which work with both JUnit 5 and JUnit 6.

1. Download a `junit-platform-console-standalone` jar from
   <https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/>
   - JUnit 6 (version 6.x) needs **Java 17 or later**.
   - On Java 8 to 16, use the latest JUnit 5 launcher (version 1.14.x).
2. From the project folder (replace the jar name with the file you downloaded; on macOS/Linux use `:` instead of `;` in the class path):

```powershell
javac -d out main/*.java
javac -cp "out;junit-platform-console-standalone-6.1.3.jar" -d out test/*.java
java -jar junit-platform-console-standalone-6.1.3.jar execute --class-path out --select-class MainGameVer2Test --select-class FighterTest --select-class BattleEngineTest
```

The old `main/MainGameVer2Test.java` (plain Java checks) has been replaced by the JUnit tests in `test/`; delete it if it is still in your `main` folder.

### What is tested (33 tests)

| Test class | Covers |
| --- | --- |
| `MainGameVer2Test` | Move names and damage formulas; special power names and damage by grade; trivia scoring (wrong = 20, correct = 20 to 90, clamping, faster never scores lower); the 20-question bank; the six bosses and their exact stats; unknown boss rejected; answers typed before the timer starts are ignored; replay prompt re-asks on invalid input; closed input is reported cleanly |
| `FighterTest` | Starts at 100 HP; damage cannot take HP below 0; healing cannot take HP above 100 and reports the HP actually restored; the special power is usable once |
| `BattleEngineTest` | Turn order when the player is faster, when the boss is faster, and on a speed tie; a knockout ends the battle before the other side retaliates (both directions); no further turns after a knockout; the 100 HP cap while defending; bosses do not heal; the engine rejects a second special move; the move menu hides and rejects a second special and re-asks on bad input; the computer only picks moves 1 to 3 |

### Defect found by the tests

`BattleEngine.playTurn()` had no check that the battle was already over. After a knockout, the engine would still run another turn, so the winner attacked the defeated fighter again (and the player would be prompted for a move). The console game never triggered this because its loop checks `isOver()` first, but the engine is meant to enforce the rules itself.

- Failing test: `BattleEngineTest.battleRejectsTurnsAfterKnockout`
- Fix: `playTurn()` now throws `IllegalStateException("The battle is already over.")` if the battle has ended
- Diff and test output before and after: `test-evidence/`