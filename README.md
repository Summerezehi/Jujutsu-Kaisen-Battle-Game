# Jujutsu Kaisen Battle Game

A console battle game where you create a sorcerer, answer Jujutsu Kaisen trivia to build your stats, and fight a randomly selected cursed enemy.
The main game is located in the folder "main" - the earlier versions of the game are located in "version-1"

## Requirements

- Java 8 or later
- A terminal or console that supports text input

## Start the Game

Open a terminal in the project folder and run:

```powershell
cd main
javac MainGameVer2.java
java MainGameVer2
```

The game is interactive, so enter text and press **Enter** when prompted.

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
   - Correct and faster answers produce higher stats; wrong answers or timeouts set the stat to 10.
   - Every fighter begins with 100 HP.

4. **Fight a random boss.**
   - Possible bosses are Sukuna, Mahito, Jogo, Junpei, Toji, and Hanami.
   - The fighter with the higher Speed stat attacks first.
   - If Speed stats are equal, the first attacker is chosen randomly.

## Battle Commands

During your turn, enter one of these numbers:

| Choice | Command | Effect |
| --- | --- | --- |
| `1` | Attack | Uses your Attack stat and deals a basic weapon attack |
| `2` | Defend | Uses your Defense stat and restores 10 HP; HP cannot exceed 100 |
| `3` | Speed attack | Uses your Speed stat for a fast attack |
| `4` | Special power | Deals fixed damage and can only be used once per battle |

If a choice has not been unlocked or used, enter `1`, `2`, or `3` only. The special power remains unavailable after you use it.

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
- **Trivia score range:** 10 to 80 points per stat

The boss uses Attack, Defense, and Speed moves automatically. A correct defense choice is especially useful when your HP is low because it deals defense-based damage and restores HP.

## Ending the Battle

- Defeat the boss by reducing its HP to 0.
- The game ends immediately if your HP reaches 0.
- If both fighters reach 0 HP, the battle is a draw.
- The game displays both fighters' remaining HP after each round.
- After the result, enter `Yes` to play another round or `No` to exit.

The game will keep your sorcerer name, but each new round rolls a new grade, trivia stats, and boss.