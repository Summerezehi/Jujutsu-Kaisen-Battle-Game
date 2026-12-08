import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

// Fight rules: turn order, knockouts, healing and the one-use special power.
class BattleEngineTest {

    // Plays back a fixed list of moves, and fails loudly if asked for more than it was given.
    static class ScriptedController extends BattleEngine.TurnController {
        private final int[] moves;
        private int asked = 0;

        ScriptedController(int... moves) {
            this.moves = moves;
        }

        int timesAsked() {
            return asked;
        }

        @Override
        int chooseMove(Fighter fighter) {
            if (asked >= moves.length) {
                throw new AssertionError("Controller was asked for move #" + (asked + 1)
                        + " but only " + moves.length + " were scripted");
            }
            return moves[asked++];
        }
    }

    private static Fighter hero(int attack, int defense, int speed) {
        return new Fighter("Hero", attack, defense, speed, true);
    }

    private static Fighter villain(int attack, int defense, int speed) {
        return new Fighter("Villain", attack, defense, speed, false);
    }

    private static MainGameVer2.GameInput inputOf(String text) {
        return new MainGameVer2.GameInput(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    // ----- Turn order -----

    @Test
    void fasterPlayerGoesFirstThenTurnsAlternate() {
        Fighter hero = hero(10, 10, 80);
        Fighter villain = villain(10, 10, 50);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.ATTACK, BattleEngine.ATTACK),
                villain, new ScriptedController(BattleEngine.ATTACK, BattleEngine.ATTACK));

        assertTrue(engine.isPlayerTurn(), "Player is faster, so the player starts");
        String first = engine.playTurn();
        assertTrue(first.startsWith("Hero used"), "First turn is the player's: " + first);
        assertFalse(engine.isPlayerTurn(), "Then it is the boss's turn");
        String second = engine.playTurn();
        assertTrue(second.startsWith("Villain used"), "Second turn is the boss's: " + second);
        assertTrue(engine.isPlayerTurn(), "Then back to the player");
    }

    @Test
    void fasterBossGoesFirstThenTurnsAlternate() {
        Fighter hero = hero(10, 10, 50);
        Fighter villain = villain(10, 10, 80);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.ATTACK, BattleEngine.ATTACK),
                villain, new ScriptedController(BattleEngine.ATTACK, BattleEngine.ATTACK));

        assertFalse(engine.isPlayerTurn(), "Boss is faster, so the boss starts");
        String first = engine.playTurn();
        assertTrue(first.startsWith("Villain used"), "First turn is the boss's: " + first);
        assertEquals(96, hero.getHp(), "Boss attack (10 x 0.4 = 4) hit the player");
        assertTrue(engine.isPlayerTurn(), "Then it is the player's turn");
        String second = engine.playTurn();
        assertTrue(second.startsWith("Hero used"), "Second turn is the player's: " + second);
    }

    @Test
    void equalSpeedPicksEitherSideFirst() {
        int playerFirst = 0;
        for (int i = 0; i < 200; i++) {
            BattleEngine engine = new BattleEngine(
                    hero(10, 10, 60), new ScriptedController(),
                    villain(10, 10, 60), new ScriptedController());
            if (engine.isPlayerTurn()) {
                playerFirst++;
            }
        }
        assertTrue(playerFirst > 0, "Player sometimes goes first on a speed tie");
        assertTrue(playerFirst < 200, "Boss sometimes goes first on a speed tie");
    }

    // ----- Knockout before retaliation -----

    @Test
    void playerKnockoutEndsBattleBeforeBossRetaliates() {
        Fighter hero = hero(10, 10, 90);
        hero.giveSpecial("Finisher", 100);
        Fighter villain = villain(80, 80, 10);
        ScriptedController villainMoves = new ScriptedController();   // must never be asked
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.SPECIAL), villain, villainMoves);

        String result = engine.playTurn();

        assertTrue(result.contains("dealt 100 damage"), "Finisher deals 100: " + result);
        assertEquals(0, villain.getHp(), "Boss is knocked out");
        assertEquals(100, hero.getHp(), "Boss never got to hit back");
        assertEquals(0, villainMoves.timesAsked(), "Boss was never asked for a move");
        assertTrue(engine.isOver(), "Battle is over");
        assertTrue(engine.playerWon(), "Player won");
    }

    @Test
    void bossKnockoutEndsBattleBeforePlayerRetaliates() {
        Fighter hero = hero(10, 10, 10);
        Fighter villain = villain(300, 10, 90);
        ScriptedController heroMoves = new ScriptedController();      // must never be asked
        BattleEngine engine = new BattleEngine(
                hero, heroMoves, villain, new ScriptedController(BattleEngine.ATTACK));

        engine.playTurn();

        assertEquals(0, hero.getHp(), "Player is knocked out");
        assertEquals(100, villain.getHp(), "Player never got to hit back");
        assertEquals(0, heroMoves.timesAsked(), "Player was never asked for a move");
        assertTrue(engine.isOver(), "Battle is over");
        assertFalse(engine.playerWon(), "Player lost");
    }

    @Test
    void battleRejectsTurnsAfterKnockout() {
        Fighter hero = hero(10, 10, 90);
        hero.giveSpecial("Finisher", 100);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.SPECIAL),
                villain(10, 10, 10), new ScriptedController());
        engine.playTurn();
        assertTrue(engine.isOver(), "Battle is over after the knockout");

        assertThrows(IllegalStateException.class, () -> engine.playTurn());
    }

    // ----- HP cap and healing -----

    @Test
    void defendHealingIsCappedAtOneHundredHp() {
        Fighter hero = hero(50, 40, 10);
        Fighter villain = villain(12, 10, 90);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.DEFENSE),
                villain, new ScriptedController(BattleEngine.ATTACK));

        engine.playTurn();                                  // boss hits for 4: player at 96
        assertEquals(96, hero.getHp(), "Player at 96 HP");
        String defend = engine.playTurn();                  // player defends: +10 would be 106

        assertEquals(100, hero.getHp(), "HP is capped at 100");
        assertTrue(defend.contains("restored 4 HP"), "Message reports the 4 HP actually restored: " + defend);
    }

    @Test
    void defendAtFullHpRestoresNothing() {
        Fighter hero = hero(50, 40, 90);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.DEFENSE),
                villain(10, 10, 10), new ScriptedController());

        String defend = engine.playTurn();

        assertEquals(100, hero.getHp(), "Still 100 HP");
        assertTrue(defend.contains("restored 0 HP"), "Nothing restored: " + defend);
    }

    @Test
    void bossDoesNotHealWhenDefending() {
        Fighter hero = hero(50, 10, 90);
        Fighter villain = villain(10, 10, 10);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.ATTACK),
                villain, new ScriptedController(BattleEngine.DEFENSE));

        engine.playTurn();                                  // player hits for 20: boss at 80
        assertEquals(80, villain.getHp(), "Boss at 80 HP");
        String defend = engine.playTurn();                  // boss defends

        assertEquals(80, villain.getHp(), "Boss HP unchanged by defending");
        assertFalse(defend.contains("restored"), "No healing message for the boss: " + defend);
    }

    // ----- Special power is one use -----

    @Test
    void engineRejectsASecondSpecialMove() {
        Fighter hero = hero(10, 10, 90);
        hero.giveSpecial("Black Flash", 40);
        Fighter villain = villain(10, 10, 10);
        BattleEngine engine = new BattleEngine(
                hero, new ScriptedController(BattleEngine.SPECIAL, BattleEngine.SPECIAL),
                villain, new ScriptedController(BattleEngine.ATTACK, BattleEngine.ATTACK));

        engine.playTurn();                                  // player's special: boss 100 -> 60
        assertEquals(60, villain.getHp(), "First special lands");
        engine.playTurn();                                  // boss attacks

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> engine.playTurn());
        assertTrue(error.getMessage().contains("illegal move"), "Error explains the problem: " + error.getMessage());
        assertEquals(60, villain.getHp(), "Rejected special did no damage");
        assertFalse(hero.canUse(4), "Special stays used");
    }

    @Test
    void humanMenuRejectsAndHidesASecondSpecial() {
        Fighter hero = hero(10, 10, 10);
        hero.giveSpecial("Black Flash", 40);
        BattleEngine.HumanTurnController human =
                new BattleEngine.HumanTurnController(inputOf("4\n4\n1\n"));

        PrintStream original = System.out;
        ByteArrayOutputStream firstMenu = new ByteArrayOutputStream();
        ByteArrayOutputStream secondMenu = new ByteArrayOutputStream();
        int firstChoice;
        int secondChoice;
        try {
            System.setOut(new PrintStream(firstMenu));
            firstChoice = human.chooseMove(hero);
            hero.useSpecial();
            System.setOut(new PrintStream(secondMenu));
            secondChoice = human.chooseMove(hero);
        } finally {
            System.setOut(original);
        }

        assertEquals(4, firstChoice, "Special is accepted the first time");
        assertTrue(firstMenu.toString().contains("Option 4: Black Flash"), "Menu offers the special at first");
        assertEquals(1, secondChoice, "Second '4' was rejected and the next valid answer used");
        assertFalse(secondMenu.toString().contains("Option 4"), "Menu no longer offers the special");
        assertTrue(secondMenu.toString().contains("Please choose a valid option"), "Player is told the choice is invalid");
    }

    @Test
    void humanMenuKeepsAskingUntilTheAnswerIsValid() {
        BattleEngine.HumanTurnController human =
                new BattleEngine.HumanTurnController(inputOf("abc\n9\n0\n\n2\n"));
        assertEquals(2, human.chooseMove(hero(10, 10, 10)), "Invalid answers are skipped");
    }

    // ----- Computer controller -----

    @Test
    void computerOnlyPicksTheThreeBasicMoves() {
        BattleEngine.ComputerTurnController computer = new BattleEngine.ComputerTurnController();
        Fighter boss = villain(10, 10, 10);
        boolean[] seen = new boolean[4];
        for (int i = 0; i < 300; i++) {
            int move = computer.chooseMove(boss);
            assertTrue(move >= 1 && move <= 3, "Computer move in 1..3 but was " + move);
            seen[move] = true;
        }
        assertTrue(seen[1] && seen[2] && seen[3], "All three basic moves get picked");
    }
}