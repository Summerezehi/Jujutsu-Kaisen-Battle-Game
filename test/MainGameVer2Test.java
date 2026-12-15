import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

// Game data, scoring and input handling. (Converted from the old plain-Java checks.)
class MainGameVer2Test {

    private static MainGameVer2.GameInput inputOf(String text) {
        return new MainGameVer2.GameInput(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    // ----- Moves and damage -----

    @Test
    void moveNamesAndDamage() {
        assertEquals("Attack", MainGameVer2.getMoveName(1), "Attack move name");
        assertEquals("Defense", MainGameVer2.getMoveName(2), "Defense move name");
        assertEquals("Speed", MainGameVer2.getMoveName(3), "Speed move name");
        assertEquals("Black Flash", MainGameVer2.getMoveName(4, "Black Flash"), "Special move name");
        assertEquals(40, MainGameVer2.calculateDamage(100, 50, 80, 1, 100), "Attack damage");
        assertEquals(25, MainGameVer2.calculateDamage(100, 50, 80, 2, 100), "Defense damage");
        assertEquals(24, MainGameVer2.calculateDamage(100, 50, 80, 3, 100), "Speed damage");
        assertEquals(1, MainGameVer2.calculateDamage(0, 0, 0, 1, 0), "Minimum damage");
    }

    @Test
    void specialPowers() {
        assertEquals("Wooden Staff", MainGameVer2.getSpecialPowerName(4), "Grade 4 special power");
        assertEquals("Straw Doll Technique", MainGameVer2.getSpecialPowerName(3), "Grade 3 special power");
        assertEquals("Divine Dogs", MainGameVer2.getSpecialPowerName(2), "Grade 2 special power");
        assertEquals("Black Flash", MainGameVer2.getSpecialPowerName(1), "Grade 1 special power");
        assertEquals(25, MainGameVer2.getSpecialPowerDamage(4), "Grade 4 special damage");
        assertEquals(30, MainGameVer2.getSpecialPowerDamage(3), "Grade 3 special damage");
        assertEquals(35, MainGameVer2.getSpecialPowerDamage(2), "Grade 2 special damage");
        assertEquals(40, MainGameVer2.getSpecialPowerDamage(1), "Grade 1 special damage");
    }

    // ----- Trivia -----

    // Rules: wrong answer or timeout = 20. Correct = 20 to 90, by how much of the
    // 15 seconds is left.
    @Test
    void triviaScoring() {
        assertEquals(20, MainGameVer2.scoreTriviaAnswer(false, 1.0), "Wrong answer score");
        assertEquals(90, MainGameVer2.scoreTriviaAnswer(true, 0), "Instant correct score");
        assertEquals(67, MainGameVer2.scoreTriviaAnswer(true, 5), "Correct after 5 seconds");
        assertEquals(55, MainGameVer2.scoreTriviaAnswer(true, 7.5), "Half-time correct score");
        assertEquals(20, MainGameVer2.scoreTriviaAnswer(true, 15), "Last-second correct score");
        assertEquals(90, MainGameVer2.scoreTriviaAnswer(true, -3), "Negative elapsed is clamped");
        assertEquals(20, MainGameVer2.scoreTriviaAnswer(true, 99), "Over-time is clamped");
    }

    @Test
    void fasterCorrectAnswersNeverScoreLower() {
        int previous = Integer.MAX_VALUE;
        for (double seconds = 0; seconds <= 15; seconds += 0.5) {
            int score = MainGameVer2.scoreTriviaAnswer(true, seconds);
            assertTrue(score >= 20 && score <= 90, "Score in 20..90 at " + seconds + "s");
            assertTrue(score <= previous, "Score does not rise as time passes (" + seconds + "s)");
            previous = score;
        }
    }

    @Test
    void questionBank() {
        MainGameVer2.TriviaQuestion[] bank = MainGameVer2.buildQuestions();
        assertEquals(20, bank.length, "Question count");
        Set<String> prompts = new HashSet<String>();
        for (MainGameVer2.TriviaQuestion q : bank) {
            assertTrue(q.correctAnswer >= 'A' && q.correctAnswer <= 'C', "Valid answer letter for: " + q.prompt);
            assertTrue(prompts.add(q.prompt), "Unique prompt: " + q.prompt);
        }
    }

    // ----- Bosses -----

    @Test
    void bossRoster() {
        assertEquals(Arrays.asList("Sukuna", "Mahito", "Jogo", "Junpei", "Toji", "Hanami"),
                Arrays.asList(MainGameVer2.BOSS_NAMES), "Boss roster");
    }

    // Stats are {attack, defense, speed}.
    @Test
    void bossStats() {
        assertArrayEquals(new int[] { 75, 79, 82 }, MainGameVer2.getBossStats("Sukuna"), "Sukuna stats");
        assertArrayEquals(new int[] { 55, 46, 60 }, MainGameVer2.getBossStats("Mahito"), "Mahito stats");
        assertArrayEquals(new int[] { 46, 53, 55 }, MainGameVer2.getBossStats("Jogo"), "Jogo stats");
        assertArrayEquals(new int[] { 15, 20, 30 }, MainGameVer2.getBossStats("Junpei"), "Junpei stats");
        assertArrayEquals(new int[] { 65, 75, 88 }, MainGameVer2.getBossStats("Toji"), "Toji stats");
        assertArrayEquals(new int[] { 70, 82, 71 }, MainGameVer2.getBossStats("Hanami"), "Hanami stats");
    }

    @Test
    void everyBossHasThreeStatsInRange() {
        for (String boss : MainGameVer2.BOSS_NAMES) {
            int[] stats = MainGameVer2.getBossStats(boss);
            assertEquals(3, stats.length, "Stat count for " + boss);
            for (int value : stats) {
                assertTrue(value >= 1 && value <= 100, "Stat in range for " + boss);
            }
        }
    }

    @Test
    void unknownBossThrows() {
        assertThrows(IllegalArgumentException.class, () -> MainGameVer2.getBossStats("Nobody"));
    }

    // ----- Input timing -----

    // Answers typed before the timer starts must be ignored; later ones accepted.
    @Test
    void earlyAnswersAreIgnored() throws IOException, InterruptedException {
        PipedOutputStream out = new PipedOutputStream();
        MainGameVer2.GameInput gameInput = new MainGameVer2.GameInput(new PipedInputStream(out));
        out.write("A\n".getBytes());
        out.flush();
        Thread.sleep(150);

        long timerStart = System.nanoTime();
        MainGameVer2.LineInput early = gameInput.readLineFor(1, TimeUnit.SECONDS, timerStart);
        assertNull(early, "Early answer is ignored (timeout)");

        out.write("B\n".getBytes());
        out.flush();
        MainGameVer2.LineInput onTime = gameInput.readLineFor(2, TimeUnit.SECONDS, timerStart);
        assertTrue(onTime != null && "B".equals(onTime.value), "On-time answer is accepted");
        out.close();
    }

    // ----- Replay prompt and closed input -----

    @Test
    void replayPromptAsksAgainUntilAnswerIsValid() {
        assertTrue(MainGameVer2.askPlayAgain(inputOf("maybe\n\nY\n")), "Y after two invalid answers means play again");
    }

    @Test
    void replayPromptAcceptsNo() {
        assertFalse(MainGameVer2.askPlayAgain(inputOf("No\n")), "No means stop");
        assertFalse(MainGameVer2.askPlayAgain(inputOf("n\n")), "n means stop");
    }

    @Test
    void closedInputEndsTheReplayPromptCleanly() {
        assertThrows(MainGameVer2.InputClosedException.class, () -> MainGameVer2.askPlayAgain(inputOf("maybe\n")));
    }

    @Test
    void readLineReturnsLinesThenReportsClosedInput() {
        MainGameVer2.GameInput input = inputOf("Gojo\n");
        assertEquals("Gojo", input.readLine(), "First line is returned");
        assertThrows(MainGameVer2.InputClosedException.class, () -> input.readLine());
    }
}
