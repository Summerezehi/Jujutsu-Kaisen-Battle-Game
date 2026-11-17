
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class MainGamerVer2 {

    public static void main(String[] args) {
        // Testing: use --test to run helper-method checks without starting the game.
        if (args.length == 1 && "--test".equals(args[0])) {
            runTests();
            return;
        }

        GameInput input = new GameInput(System.in);

        System.out.println("Hello and welcome to Jujutsu Kaisen: The Game!");

        System.out.println("What is your sorcerer name?");

        String userSorcererName = input.readLine();
        if (userSorcererName.trim().isEmpty()) {
            System.out.println("Please enter a valid first name.");
            userSorcererName = input.readLine();
        }

        boolean playAgain;
        do {
            playAgain = playGame(input, userSorcererName);
        } while (playAgain);
        System.out.println("Thank you for playing Jujutsu Kaisen: The Game!");
    }

    private static boolean playGame(GameInput input, String userSorcererName) {
        System.out.println("Welcome back, " + userSorcererName + "!");
        System.out.println("Please roll for your special grade!");
        int userGrade = (int) (Math.random() * 4) + 1;
        String userSpecialGrade = "Grade " + userGrade;
        String specialPower = getSpecialPowerName(userGrade);
        System.out.println("You have rolled a " + userSpecialGrade + "! You will receive a power up: " + specialPower + ".");

        waitForNextContent();
        System.out.println("Answer three randomly selected Jujutsu Kaisen trivia questions to set your stats.");

        int userHP = 100;
        int[] userStats = runTriviaQuiz(input);
        int userAttack = userStats[0];
        int userDefense = userStats[1];
        int userSpeed = userStats[2];
        System.out.println("Your stats are Attack: " + userAttack + ", Defense: " + userDefense + ", and Speed: " + userSpeed + ".");
        System.out.println("With your special grade of " + userSpecialGrade + ", you will have an advantage in battle!");

        waitForNextContent();

        String[] bossNames = {"Sukuna", "Mahito", "Jogo", "Junpei", "Toji", "Hanami"};
        int bossIndex = (int) (Math.random() * bossNames.length);
        String chosenBoss = bossNames[bossIndex];

        int bossAttack = 0;
        int bossDefense = 0;
        int bossSpeed = 0;

        switch (chosenBoss) {
            case "Sukuna":
                bossAttack = 75;
                bossDefense = 79;
                bossSpeed = 82;
                break;
            case "Mahito":
                bossAttack = 55;
                bossDefense = 46;
                bossSpeed = 60;
                break;
            case "Jogo":
                bossAttack = 46;
                bossDefense = 53;
                bossSpeed = 55;
                break;

            case "Junpei":
                bossAttack = 15;
                bossDefense = 20;
                bossSpeed = 30;
                break;
            case "Toji":
                bossAttack = 65;
                bossDefense = 75;
                bossSpeed = 88;
                break;
            case "Hanami":
                bossAttack = 70;
                bossDefense = 82;
                bossSpeed = 71;
                break;

        }

        int bossHP = 100;

       
        System.out.println("The enemy you will face is " + chosenBoss + "!");
        System.out.println(chosenBoss + "'s Statistics are: Attack: " + bossAttack + ", Defense: " + bossDefense + ", Speed: " + bossSpeed);
        waitForNextContent();
        System.out.println("Let the battle begin!");

        boolean specialPowerAvailable = true;
        boolean userStarts = userSpeed >= bossSpeed;
        if (userSpeed > bossSpeed) {
            System.out.println("You are faster than " + chosenBoss + "! You will attack first!");
        } else if (userSpeed < bossSpeed) {
            System.out.println(chosenBoss + " is faster than you! " + chosenBoss + " will attack first!");
        } else {
            System.out.println("You and " + chosenBoss + " have the same speed! The first attacker will be determined randomly.");
            userStarts = (Math.random() < 0.5);
            if (userStarts) {
                System.out.println("You will attack first!");
            } else {
                System.out.println(chosenBoss + " will attack first!");
            }
        }
 waitForNextContent();
        while (userHP > 0 && bossHP > 0) {
            if (userStarts) {
                int userMove = getPlayerAttackChoice(input, specialPowerAvailable, specialPower);
                String userMoveName = getMoveName(userMove, specialPower);
                int userDamage = userMove == 4
                        ? getSpecialPowerDamage(userGrade)
                        : calculateDamage(userAttack, userDefense, userSpeed, userMove, userHP);
                if (userMove == 4) {
                    specialPowerAvailable = false;
                }
                bossHP -= userDamage;

                if (userMove == 2) {
                    userHP = Math.min(100, userHP + 10);
                    System.out.println("You defended and restored 10 HP.");
                }

                if (bossHP < 0) {
                    bossHP = 0;
                }
                System.out.println("You used " + userMoveName + " and dealt " + userDamage + " damage to " + chosenBoss + ".");

                if (bossHP <= 0) {
                    break;
                }

                int bossMove = (int) (Math.random() * 3) + 1;
                String bossMoveName = getMoveName(bossMove);
                int bossDamage = calculateDamage(bossAttack, bossDefense, bossSpeed, bossMove, bossHP);
                userHP -= bossDamage;
                if (userHP < 0) {
                    userHP = 0;
                }
                System.out.println(chosenBoss + " used " + bossMoveName + " and dealt " + bossDamage + " damage to you.");
            } else {
                int bossMove = (int) (Math.random() * 3) + 1;
                String bossMoveName = getMoveName(bossMove);
                int bossDamage = calculateDamage(bossAttack, bossDefense, bossSpeed, bossMove, bossHP);
                userHP -= bossDamage;
                if (userHP < 0) {
                    userHP = 0;
                }
                System.out.println(chosenBoss + " used " + bossMoveName + " and dealt " + bossDamage + " damage to you.");

                if (userHP <= 0) {
                    break;
                }

                waitForNextContent();
                int userMove = getPlayerAttackChoice(input, specialPowerAvailable, specialPower);
                String userMoveName = getMoveName(userMove, specialPower);
                int userDamage = userMove == 4
                        ? getSpecialPowerDamage(userGrade)
                        : calculateDamage(userAttack, userDefense, userSpeed, userMove, userHP);
                if (userMove == 4) {
                    specialPowerAvailable = false;
                }
                bossHP -= userDamage;

                if (userMove == 2) {
                    userHP = Math.min(100, userHP + 10);
                    System.out.println("You defended and restored 10 HP.");
                }

                if (bossHP < 0) {
                    bossHP = 0;
                }
                System.out.println("You used " + userMoveName + " and dealt " + userDamage + " damage to " + chosenBoss + ".");
            }

            System.out.println("Your HP: " + userHP + " | " + chosenBoss + "'s HP: " + bossHP);
            if (userHP > 0 && bossHP > 0) {
                waitForNextContent();
            }
        }

        if (userHP <= 0 && bossHP <= 0) {
            System.out.println("Both fighters are down! It is a draw!");
        } else if (userHP <= 0) {
            System.out.println("You have been defeated by " + chosenBoss + ".");
        } else {
            System.out.println("You defeated " + chosenBoss + "!");
        }

        System.out.println("Would you like to play again? (Yes/No)");
        String playAgainChoice = input.readLine().trim().toLowerCase();
        return playAgainChoice.equals("yes");
    }

        private static int[] runTriviaQuiz(GameInput input) {
        TriviaQuestion[] questions = {
                new TriviaQuestion("Who is the main character of Jujutsu Kaisen?", "Gojo", "Yuji", "Megumi", 'B'),
                new TriviaQuestion("Who teaches first-year students at Tokyo Jujutsu High?", "Satoru Gojo", "Kento Nanami", "Suguru Geto", 'A'),
                new TriviaQuestion("Which technique is associated with Megumi Fushiguro?", "Cursed Speech", "Ten Shadows Technique", "Boogie Woogie", 'B'),
                new TriviaQuestion("What weapon does Nobara Kugisaki commonly use?", "A hammer and nails", "A sword and shield", "A bow and arrows", 'A'),
                new TriviaQuestion("What title is given to Ryomen Sukuna?", "The King of Curses", "The Strongest Curse User", "The Curse Doctor", 'A'),
                new TriviaQuestion("What is cursed energy primarily produced from?", "Positive emotions", "Negative emotions", "Physical strength", 'B'),
                new TriviaQuestion("What kind of being is Panda?", "A shikigami", "A cursed corpse", "A human sorcerer", 'B'),
                new TriviaQuestion("Which school does Mai Zenin attend?", "Tokyo Jujutsu High", "Kyoto Jujutsu High", "Hokkaido Jujutsu High", 'B'),
                new TriviaQuestion("What was Kento Nanami's former profession?", "Teacher", "Salaryman", "Police officer", 'B'),
                new TriviaQuestion("What is a Domain Expansion?", "A barrier technique that manifests a user's innate domain", "A type of cursed tool", "A special grade curse", 'A'),
                new TriviaQuestion("What is Suguru Geto's cursed technique?", "Manipulating cursed spirits", "Copying physical objects", "Controlling shadows", 'A'),
                new TriviaQuestion("What did Yuji Itadori eat that brought Sukuna into him?", "A cursed finger", "A cursed talisman", "A cursed tooth", 'A'),
                new TriviaQuestion("What is Shoko Ieiri known for doing at Tokyo Jujutsu High?", "Treating injuries as a doctor", "Training weapons users", "Teaching Domain Expansion", 'A'),
                new TriviaQuestion("What ability is associated with Toge Inumaki?", "Cursed Speech", "Ten Shadows", "Ratio Technique", 'A'),
                new TriviaQuestion("Who is the main character of the prequel film Jujutsu Kaisen 0?", "Yuta Okkotsu", "Aoi Todo", "Junpei Yoshino", 'A'),
                new TriviaQuestion("Which natural feature is associated with the cursed spirit Jogo?", "The ocean", "Volcanoes", "Forests", 'B'),
                new TriviaQuestion("What can Mahito manipulate with his technique?", "Souls", "Memories", "Weather", 'A'),
                new TriviaQuestion("What is the name of Aoi Todo's technique?", "Boogie Woogie", "Cursed Speech", "Idle Transfiguration", 'A'),
                new TriviaQuestion("What is Maki Zenin especially skilled at using?", "Cursed tools and weapons", "Shikigami", "Cursed Speech", 'A'),
                new TriviaQuestion("What is the name of Junpei Yoshino's shikigami?", "Moon Dregs", "Divine Dog", "Rainbow Dragon", 'A')
        };
        String[] statNames = {"Attack", "Defense", "Speed"};
        int[] stats = new int[statNames.length];

        for (int i = questions.length - 1; i > 0; i--) {
            int swapIndex = (int) (Math.random() * (i + 1));
            TriviaQuestion question = questions[i];
            questions[i] = questions[swapIndex];
            questions[swapIndex] = question;
        }

        System.out.println("You will answer 3 questions. Correct answers and faster responses earn higher stats.");
        for (int i = 0; i < stats.length; i++) {
            TriviaQuestion question = questions[i];
            long questionAskedAt = System.nanoTime();
            System.out.println();
            System.out.println("Question " + (i + 1) + " of 3 - " + statNames[i]);
            System.out.println(question.prompt);
            System.out.println("A. " + question.optionA);
            System.out.println("B. " + question.optionB);
            System.out.println("C. " + question.optionC);
            System.out.println("Enter A, B, or C. You have 15 seconds; the timer starts in 5 seconds.");
            pauseForSeconds(5);
            System.out.println("Timer started: 15 seconds to answer.");
            long timerStartedAt = System.nanoTime();
            LineInput answer = input.readLineFor(15, TimeUnit.SECONDS, questionAskedAt);
            if (answer == null) {
                stats[i] = 10;
                System.out.println("Time is up. The correct answer was " + question.correctAnswer + ".");
                continue;
            }

            String selectedOption = answer.value.trim().toUpperCase();
            char selectedAnswer = selectedOption.length() == 1 ? selectedOption.charAt(0) : '\0';
            if (selectedAnswer == question.correctAnswer) {
                double elapsedSeconds = Math.max(0, answer.receivedAt - timerStartedAt) / 1_000_000_000.0;
                double timeRemaining = Math.max(0, 15.0 - elapsedSeconds);
                stats[i] = 10 + (int) Math.round(70 * timeRemaining / 15.0);
                System.out.println("Correct! Your " + statNames[i] + " stat is " + stats[i] + ".");
            } else {
                stats[i] = 10;
                System.out.println("Not quite. The correct answer was " + question.correctAnswer + ". Your " + statNames[i] + " stat is 10.");
            }
        }

        return stats;
    }

    private static void pauseForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The game was interrupted while waiting to continue.", exception);
        }
    }

    private static int getPlayerAttackChoice(GameInput input, boolean specialPowerAvailable, String specialPower) {
        System.out.println("Select which attack you would like to use:");
        System.out.println("Option 1: Attack with your weapon");
        System.out.println("Option 2: Defend yourself");
        System.out.println("Option 3: Speed attack");

        if (specialPowerAvailable) {
            System.out.println("Option 4: " + specialPower + " (one use)");
        }

        while (true) {
            String move = input.readLine().trim();
            try {
                int choice = Integer.parseInt(move);
                if (choice >= 1 && choice <= 3 || choice == 4 && specialPowerAvailable) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
                // Prompt again when the input is not a move number.
            }
            System.out.println("Please choose a valid option shown above.");
        }
    }

    public static String getMoveName(int move) {
        if (move == 1) {
            return "Attack";
        } else if (move == 2) {
            return "Defense";
        }
        return "Speed";
    }

    private static String getMoveName(int move, String specialPower) {
        return move == 4 ? specialPower : getMoveName(move);
    }

    private static String getSpecialPowerName(int grade) {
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

    private static int getSpecialPowerDamage(int grade) {
        return 25 + (4 - grade) * 5;
    }

    private static void waitForNextContent() {
        int seconds = 5 + (int) (Math.random() * 3);
        System.out.println("Take a moment to read. Continuing in " + seconds + " seconds...");
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The game was interrupted while waiting to continue.", exception);
        }
    }

    public static int calculateDamage(int attackStat, int defenseStat, int speedStat, int move, int currentHP) {
        int chosenStat = 0;

        if (move == 1) {
            chosenStat = (int) (attackStat * 0.4);
        } else if (move == 2) {
            chosenStat = (int) (defenseStat * 0.3) + (int) (currentHP * 0.1);
        } else {
            chosenStat = (int) (speedStat * 0.3);
        }

        if (chosenStat < 1) {
            chosenStat = 1;
        }

        return chosenStat;
    }

        // Testing: verify representative outputs from the game's helper methods.
    private static void runTests() {
        assertEquals("Attack move name", "Attack", getMoveName(1));
        assertEquals("Defense move name", "Defense", getMoveName(2));
        assertEquals("Speed move name", "Speed", getMoveName(3));
        assertEquals("Attack damage", 40, calculateDamage(100, 50, 80, 1, 100));
        assertEquals("Defense damage", 25, calculateDamage(100, 50, 80, 2, 100));
        assertEquals("Speed damage", 24, calculateDamage(100, 50, 80, 3, 100));
        assertEquals("Minimum damage", 1, calculateDamage(0, 0, 0, 1, 0));
        assertEquals("Grade 4 special power", "Wooden Staff", getSpecialPowerName(4));
        assertEquals("Grade 1 special power damage", 40, getSpecialPowerDamage(1));
        System.out.println("All battle4 tests passed.");
    }

    private static void assertEquals(String testName, int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError(testName + ": expected " + expected + " but got " + actual);
        }
    }

    private static void assertEquals(String testName, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(testName + ": expected \"" + expected + "\" but got \"" + actual + "\"");
        }
    }

      private static final class TriviaQuestion {
        private final String prompt;
        private final String optionA;
        private final String optionB;
        private final String optionC;
        private final char correctAnswer;

        private TriviaQuestion(String prompt, String optionA, String optionB, String optionC, char correctAnswer) {
            this.prompt = prompt;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.correctAnswer = correctAnswer;
        }
    }

    private static final class LineInput {
        private final String value;
        private final IOException error;
        private final boolean endOfInput;
        private final long receivedAt;

        private LineInput(String value, IOException error, boolean endOfInput, long receivedAt) {
            this.value = value;
            this.error = error;
            this.endOfInput = endOfInput;
            this.receivedAt = receivedAt;
        }
    }

    private static final class GameInput {
        private final BufferedReader reader;
        private final LinkedBlockingQueue<LineInput> lines = new LinkedBlockingQueue<LineInput>();

        private GameInput(InputStream stream) {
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

        private String readLine() {
            LineInput line = takeLine();
            if (line.error != null) {
                throw new IllegalStateException("Unable to read game input.", line.error);
            }
            if (line.endOfInput) {
                throw new IllegalStateException("No more game input is available.");
            }
            return line.value;
        }

        private LineInput readLineFor(long timeout, TimeUnit unit, long notBefore) {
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
                        throw new IllegalStateException("No more game input is available.");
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

        private LineInput takeLine() {
            try {
                return lines.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("The game was interrupted while waiting for input.", exception);
            }
        }

    }
}
