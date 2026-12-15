# Jujutsu Kaisen Battle Game

A Java console game where timed trivia sets your Attack, Defense, and Speed before you face a random boss. Your sorcerer grade determines your one-use special move.

## Installation

Use JDK 17 or newer. Run from the project folder.

```powershell
javac -d out/game main/MainGameVer2.java main/BattleEngine.java main/Fighter.java
java -cp out/game MainGameVer2
```

## Usage and Examples

Enter your name and answer three questions with A, B, or C. In battle, enter `1, 2 or 3` to use basic fighting or `4` to use your special attack. Enter `Y` at the end to replay.

## Tests

Use the test runner in the VDI.
