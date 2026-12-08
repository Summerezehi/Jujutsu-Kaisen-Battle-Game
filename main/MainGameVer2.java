import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

// The game itself: prompts, trivia and the order things happen in.
// Fighter.java holds a fighter's HP and stats; BattleEngine.java holds the
// fight rules and the human/computer move choosers.
public class MainGameVer2 {

    public static void main(String[] args) {
        GameInput input = new GameInput(System.in);

        try {
            System.out.println("Hello and welcome to Jujutsu Kaisen: The Game!");
            System.out.println("What is your sorcerer name?");

            String name = input.readLine();
            while (name.trim().isEmpty()) {
                System.out.println("Please enter a valid first name.");
                name = input.readLine();
            }
            name = name.trim();

            boolean playAgain = true;
            while (playAgain) {
                playRound(input, name);
                playAgain = askPlayAgain(input);
            }
            System.out.println("Thank you for playing Jujutsu Kaisen: The Game!");
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("Input closed. Thank you for playing Jujutsu Kaisen: The Game!");
        }
    }

    private static void playRound(GameInput input, String name) {
        System.out.println("Welcome back, " + name + "!");
        System.out.println("Please roll for your special grade!");
        int grade = (int) (Math.random() * 4) + 1;
        String specialName = getSpecialPowerName(grade);
        System.out.println("You have rolled a Grade " + grade + "! You will receive a power up: " + specialName + ".");

        waitForNextContent();
        System.out.println("Answer three randomly selected Jujutsu Kaisen trivia questions to set your stats.");

        int[] stats = runTriviaQuiz(input);
        Fighter player = new Fighter(name, stats[0], stats[1], stats[2], true);
        player.giveSpecial(specialName, getSpecialPowerDamage(grade));
        System.out.println("Your stats are Attack: " + player.attack + ", Defense: " + player.defense + ", and Speed: "
                + player.speed + ".");
        System.out.println("With your special grade of Grade " + grade + ", you will have an advantage in battle!");

        waitForNextContent();

        String bossName = BOSS_NAMES[(int) (Math.random() * BOSS_NAMES.length)];
        int[] bossStats = getBossStats(bossName);
        Fighter boss = new Fighter(bossName, bossStats[0], bossStats[1], bossStats[2], false);

        System.out.println("The enemy you will face is " + boss.name + "!");
        System.out.println(boss.name + "'s Statistics are: Attack: " + boss.attack + ", Defense: " + boss.defense
                + ", Speed: " + boss.speed);
        waitForNextContent();
        System.out.println("Let the battle begin!");

        // The player and the boss use the same engine; only their controllers differ.
        BattleEngine engine = new BattleEngine(
                player, new BattleEngine.HumanTurnController(input),
                boss, new BattleEngine.ComputerTurnController());

        if (player.speed == boss.speed) {
            System.out.println(
                    "You and " + boss.name + " have the same speed! The first attacker will be determined randomly.");
        }
        if (engine.isPlayerTurn()) {
            System.out.println("You will attack first!");
        } else {
            System.out.println(boss.name + " will attack first!");
        }
        waitForNextContent();

        while (!engine.isOver()) {
            boolean bossIsActing = !engine.isPlayerTurn();
            System.out.println(engine.playTurn());
            System.out.println(player.name + " HP: " + player.getHp() + " | " + boss.name + " HP: " + boss.getHp());
            if (!engine.isOver() && bossIsActing) {
                waitForNextContent();
            }
        }

        if (engine.playerWon()) {
            System.out.println("You defeated " + boss.name + "!");
        } else {
            System.out.println("You have been defeated by " + boss.name + ".");
        }
    }

    static boolean askPlayAgain(GameInput input) {
        System.out.println("Would you like to play again? (Yes/No)");
        while (true) {
            String answer = input.readLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("y")) {
                return true;
            }
            if (answer.equals("no") || answer.equals("n")) {
                return false;
            }
            System.out.println("Please enter Yes or No.");
        }
    }

    private static int[] runTriviaQuiz(GameInput input) {
        TriviaQuestion[] questions = buildQuestions();
        String[] statNames = { "Attack", "Defense", "Speed" };
        int[] stats = new int[3];

        // shuffle
        for (int i = questions.length - 1; i > 0; i--) {
            int swapIndex = (int) (Math.random() * (i + 1));
            TriviaQuestion temp = questions[i];
            questions[i] = questions[swapIndex];
            questions[swapIndex] = temp;
        }

        System.out.println("You will answer 3 questions. Correct answers and faster responses earn higher stats.");
        for (int i = 0; i < 3; i++) {
            TriviaQuestion question = questions[i];
            System.out.println();
            System.out.println("Question " + (i + 1) + " of 3 - " + statNames[i]);
            System.out.println(question.prompt);
            System.out.println("A. " + question.optionA);
            System.out.println("B. " + question.optionB);
            System.out.println("C. " + question.optionC);
            System.out.println(
                    "Enter A, B, or C. You have 15 seconds; the timer starts in 5 seconds (answers typed before then are ignored).");
            pause(5);
            System.out.println("Timer started: 15 seconds to answer.");
            long timerStartedAt = System.nanoTime();
            LineInput answer = input.readLineFor(15, TimeUnit.SECONDS, timerStartedAt);

            if (answer == null) {
                stats[i] = scoreTriviaAnswer(false, 15);
                System.out.println("Time is up. The correct answer was " + question.correctAnswer + ".");
                continue;
            }

            String chosen = answer.value.trim().toUpperCase();
            if (chosen.length() == 1 && chosen.charAt(0) == question.correctAnswer) {
                double seconds = Math.max(0, answer.receivedAt - timerStartedAt) / 1_000_000_000.0;
                stats[i] = scoreTriviaAnswer(true, seconds);
                System.out.println("Correct! Your " + statNames[i] + " stat is " + stats[i] + ".");
            } else {
                stats[i] = scoreTriviaAnswer(false, 0);
                System.out.println("Not quite. The correct answer was " + question.correctAnswer + ". Your "
                        + statNames[i] + " stat is " + stats[i] + ".");
            }
        }
        return stats;
    }
 
    private static void waitForNextContent() {
        int seconds = 5 + (int) (Math.random() * 3);
        System.out.println("Take a moment to read. Continuing in " + seconds + " seconds...");
        pause(seconds);
    }

    private static void pause(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The game was interrupted while waiting.", e);
        }
    }

    // ---------- Game data ----------

    static final String[] BOSS_NAMES = { "Sukuna", "Mahito", "Jogo", "Junpei", "Toji", "Hanami" };

    // Returns {attack, defense, speed} for a boss.
    static int[] getBossStats(String boss) {
        switch (boss) {
            case "Sukuna":
                return new int[] { 75, 79, 82 };
            case "Mahito":
                return new int[] { 55, 46, 60 };
            case "Jogo":
                return new int[] { 46, 53, 55 };
            case "Junpei":
                return new int[] { 15, 20, 30 };
            case "Toji":
                return new int[] { 65, 75, 88 };
            case "Hanami":
                return new int[] { 70, 82, 71 };
            default:
                throw new IllegalArgumentException("Unknown boss: " + boss);
        }
    }

    static String getSpecialPowerName(int grade) {
        switch (grade) {
            case 4:
                return "Wooden Staff";
            case 3:
                return "Straw Doll Technique";
            case 2:
                return "Divine Dogs";
            default:
                return "Black Flash";
        }
    }

    static int getSpecialPowerDamage(int grade) {
        return 25 + (4 - grade) * 5;
    }

    // Wrong answer or timeout = 20. Correct = 20..90 depending on time left out of
    // 15s.
    static int scoreTriviaAnswer(boolean correct, double elapsedSeconds) {
        if (!correct) {
            return 20;
        }
        double timeRemaining = Math.min(15.0, Math.max(0, 15.0 - elapsedSeconds));
        return 20 + (int) Math.round(70 * timeRemaining / 15.0);
    }

    // Thin wrappers so the existing MainGameVer2Test keeps compiling.
    public static String getMoveName(int move) {
        return BattleEngine.getMoveName(move);
    }

    static String getMoveName(int move, String specialPower) {
        return move == BattleEngine.SPECIAL ? specialPower : getMoveName(move);
    }

    public static int calculateDamage(int attackStat, int defenseStat, int speedStat, int move, int currentHP) {
        return BattleEngine.calculateDamage(attackStat, defenseStat, speedStat, move, currentHP);
    }

    static TriviaQuestion[] buildQuestions() {
        return new TriviaQuestion[] {
                new TriviaQuestion("Who is the main character of Jujutsu Kaisen?", "Gojo", "Yuji", "Megumi", 'B'),
                new TriviaQuestion("Who teaches first-year students at Tokyo Jujutsu High?", "Satoru Gojo",
                        "Kento Nanami", "Suguru Geto", 'A'),
                new TriviaQuestion("Which technique is associated with Megumi Fushiguro?", "Cursed Speech",
                        "Ten Shadows Technique", "Boogie Woogie", 'B'),
                new TriviaQuestion("What weapon does Nobara Kugisaki commonly use?", "A hammer and nails",
                        "A sword and shield", "A bow and arrows", 'A'),
                new TriviaQuestion("What title is given to Ryomen Sukuna?", "The King of Curses",
                        "The Strongest Curse User", "The Curse Doctor", 'A'),
                new TriviaQuestion("What is cursed energy primarily produced from?", "Positive emotions",
                        "Negative emotions", "Physical strength", 'B'),
                new TriviaQuestion("What kind of being is Panda?", "A shikigami", "A cursed corpse", "A human sorcerer",
                        'B'),
                new TriviaQuestion("Which school does Mai Zenin attend?", "Tokyo Jujutsu High", "Kyoto Jujutsu High",
                        "Hokkaido Jujutsu High", 'B'),
                new TriviaQuestion("What was Kento Nanami's former profession?", "Teacher", "Salaryman",
                        "Police officer", 'B'),
                new TriviaQuestion("What is a Domain Expansion?",
                        "A barrier technique that manifests a user's innate domain", "A type of cursed tool",
                        "A special grade curse", 'A'),
                new TriviaQuestion("What is Suguru Geto's cursed technique?", "Manipulating cursed spirits",
                        "Copying physical objects", "Controlling shadows", 'A'),
                new TriviaQuestion("What did Yuji Itadori eat that brought Sukuna into him?", "A cursed finger",
                        "A cursed talisman", "A cursed tooth", 'A'),
                new TriviaQuestion("What is Shoko Ieiri known for doing at Tokyo Jujutsu High?",
                        "Treating injuries as a doctor", "Training weapons users", "Teaching Domain Expansion", 'A'),
                new TriviaQuestion("What ability is associated with Toge Inumaki?", "Cursed Speech", "Ten Shadows",
                        "Ratio Technique", 'A'),
                new TriviaQuestion("Who is the main character of the prequel film Jujutsu Kaisen 0?", "Yuta Okkotsu",
                        "Aoi Todo", "Junpei Yoshino", 'A'),
                new TriviaQuestion("Which natural feature is associated with the cursed spirit Jogo?", "The ocean",
                        "Volcanoes", "Forests", 'B'),
                new TriviaQuestion("What can Mahito manipulate with his technique?", "Souls", "Memories", "Weather",
                        'A'),
                new TriviaQuestion("What is the name of Aoi Todo's technique?", "Boogie Woogie", "Cursed Speech",
                        "Idle Transfiguration", 'A'),
                new TriviaQuestion("What is Maki Zenin especially skilled at using?", "Cursed tools and weapons",
                        "Shikigami", "Cursed Speech", 'A'),
                new TriviaQuestion("What is the name of Junpei Yoshino's shikigami?", "Moon Dregs", "Divine Dog",
                        "Rainbow Dragon", 'A')
        };
    }

    static final class TriviaQuestion {

        final String prompt;
        final String optionA;
        final String optionB;
        final String optionC;
        final char correctAnswer;

        TriviaQuestion(String prompt, String optionA, String optionB, String optionC, char correctAnswer) {
            this.prompt = prompt;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.correctAnswer = correctAnswer;
        }
    }

    static final class LineInput {

        final String value;
        final IOException error;
        final boolean endOfInput;
        final long receivedAt;

        LineInput(String value, IOException error, boolean endOfInput, long receivedAt) {
            this.value = value;
            this.error = error;
            this.endOfInput = endOfInput;
            this.receivedAt = receivedAt;
        }
    }

    // Thrown when stdin is closed so main can exit cleanly.
    static final class InputClosedException extends RuntimeException {

        InputClosedException() {
            super("No more game input is available.");
        }
    }

    static final class GameInput {

        final BufferedReader reader;
        final LinkedBlockingQueue<LineInput> lines = new LinkedBlockingQueue<LineInput>();

        GameInput(InputStream stream) {
            reader = new BufferedReader(new InputStreamReader(stream));
            Thread inputReader = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            lines.put(new LineInput(line, null, false, System.nanoTime()));
                        }
                        lines.put(new LineInput(null, null, true, System.nanoTime()));
                    } catch (IOException exception) {
                        lines.offer(new LineInput(null, exception, false, System.nanoTime()));
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "game-console-input");
            inputReader.setDaemon(true);
            inputReader.start();
        }

        String readLine() {
            LineInput line = takeLine();
            if (line.error != null) {
                throw new IllegalStateException("Unable to read game input.", line.error);
            }
            if (line.endOfInput) {
                throw new InputClosedException();
            }
            return line.value;
        }

        LineInput readLineFor(long timeout, TimeUnit unit, long notBefore) {
            long timeoutNanos = unit.toNanos(timeout);
            long deadline = System.nanoTime() + timeoutNanos;
            try {
                while (true) {
                    long remainingNanos = deadline - System.nanoTime();
                    if (remainingNanos <= 0) {
                        return null;
                    }
                    LineInput line = lines.poll(remainingNanos, TimeUnit.NANOSECONDS);
                    if (line == null) {
                        return null;
                    }
                    if (line.error != null) {
                        throw new IllegalStateException("Unable to read game input.", line.error);
                    }
                    if (line.endOfInput) {
                        throw new InputClosedException();
                    }
                    if (line.receivedAt >= notBefore) {
                        return line;
                    }
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("The game was interrupted while waiting for an answer.", exception);
            }
        }

        LineInput takeLine() {
            try {
                return lines.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("The game was interrupted while waiting for input.", exception);
            }
        }
    }
}