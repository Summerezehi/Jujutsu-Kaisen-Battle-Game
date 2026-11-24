
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

// Compile and run:
// javac MainGameVer2.java MainGameVer2Test.java
// java MainGameVer2Test
public class MainGameVer2Test {
    private static int checks = 0;

    public static void main(String[] args) {
        testMoveNamesAndDamage();
        testSpecialPowers();
        testTriviaScoring();
        testQuestionBank();
        testBosses();
        testEarlyAnswersIgnored();
        System.out.println("All MainGameVer2 tests passed (" + checks + " checks).");
    }

    private static void testMoveNamesAndDamage() {
        assertEquals("Attack move name", "Attack", MainGameVer2.getMoveName(1));
        assertEquals("Defense move name", "Defense", MainGameVer2.getMoveName(2));
        assertEquals("Speed move name", "Speed", MainGameVer2.getMoveName(3));
        assertEquals("Special move name", "Black Flash", MainGameVer2.getMoveName(4, "Black Flash"));
        assertEquals("Attack damage", 40, MainGameVer2.calculateDamage(100, 50, 80, 1, 100));
        assertEquals("Defense damage", 25, MainGameVer2.calculateDamage(100, 50, 80, 2, 100));
        assertEquals("Speed damage", 24, MainGameVer2.calculateDamage(100, 50, 80, 3, 100));
        assertEquals("Minimum damage", 1, MainGameVer2.calculateDamage(0, 0, 0, 1, 0));
    }

    private static void testSpecialPowers() {
        assertEquals("Grade 4 special power", "Wooden Staff", MainGameVer2.getSpecialPowerName(4));
        assertEquals("Grade 3 special power", "Straw Doll Technique", MainGameVer2.getSpecialPowerName(3));
        assertEquals("Grade 2 special power", "Divine Dogs", MainGameVer2.getSpecialPowerName(2));
        assertEquals("Grade 1 special power", "Black Flash", MainGameVer2.getSpecialPowerName(1));
        assertEquals("Grade 4 special damage", 25, MainGameVer2.getSpecialPowerDamage(4));
        assertEquals("Grade 3 special damage", 30, MainGameVer2.getSpecialPowerDamage(3));
        assertEquals("Grade 2 special damage", 35, MainGameVer2.getSpecialPowerDamage(2));
        assertEquals("Grade 1 special damage", 40, MainGameVer2.getSpecialPowerDamage(1));
    }

    private static void testTriviaScoring() {
        assertEquals("Wrong answer score", 10, MainGameVer2.scoreTriviaAnswer(false, 1.0));
        assertEquals("Instant correct score", 80, MainGameVer2.scoreTriviaAnswer(true, 0));
        assertEquals("Half-time correct score", 45, MainGameVer2.scoreTriviaAnswer(true, 7.5));
        assertEquals("Last-second correct score", 10, MainGameVer2.scoreTriviaAnswer(true, 15));
        assertEquals("Negative elapsed is clamped", 80, MainGameVer2.scoreTriviaAnswer(true, -3));
        assertEquals("Over-time is clamped", 10, MainGameVer2.scoreTriviaAnswer(true, 99));
    }

    private static void testQuestionBank() {
        MainGameVer2.TriviaQuestion[] bank = MainGameVer2.buildQuestions();
        assertEquals("Question count", 20, bank.length);
        Set<String> prompts = new HashSet<String>();
        for (MainGameVer2.TriviaQuestion q : bank) {
            assertTrue("Valid answer letter for: " + q.prompt, q.correctAnswer >= 'A' && q.correctAnswer <= 'C');
            assertTrue("Unique prompt: " + q.prompt, prompts.add(q.prompt));
        }
    }

    private static void testBosses() {
        for (String boss : MainGameVer2.BOSS_NAMES) {
            int[] stats = MainGameVer2.getBossStats(boss);
            assertEquals("Stat count for " + boss, 3, stats.length);
            for (int value : stats) {
                assertTrue("Stat in range for " + boss, value >= 1 && value <= 100);
            }
        }
        boolean threw = false;
        try {
            MainGameVer2.getBossStats("Nobody");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assertTrue("Unknown boss throws", threw);
    }

    // Answers typed before the timer starts must be ignored; later ones accepted.
    private static void testEarlyAnswersIgnored() {
        try {
            PipedOutputStream out = new PipedOutputStream();
            MainGameVer2.GameInput gameInput = new MainGameVer2.GameInput(new PipedInputStream(out));
            out.write("A\n".getBytes());
            out.flush();
            Thread.sleep(150);

            long timerStart = System.nanoTime();
            MainGameVer2.LineInput early = gameInput.readLineFor(1, TimeUnit.SECONDS, timerStart);
            assertTrue("Early answer is ignored (timeout)", early == null);

            out.write("B\n".getBytes());
            out.flush();
            MainGameVer2.LineInput onTime = gameInput.readLineFor(2, TimeUnit.SECONDS, timerStart);
            assertTrue("On-time answer is accepted", onTime != null && "B".equals(onTime.value));
            out.close();
        } catch (IOException | InterruptedException exception) {
            throw new AssertionError("Input timer test failed: " + exception);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        checks++;
        if (!condition) {
            throw new AssertionError(testName);
        }
    }

    private static void assertEquals(String testName, int expected, int actual) {
        checks++;
        if (expected != actual) {
            throw new AssertionError(testName + ": expected " + expected + " but got " + actual);
        }
    }

    private static void assertEquals(String testName, String expected, String actual) {
        checks++;
        if (!expected.equals(actual)) {
            throw new AssertionError(testName + ": expected \"" + expected + "\" but got \"" + actual + "\"");
        }
    }
}
  