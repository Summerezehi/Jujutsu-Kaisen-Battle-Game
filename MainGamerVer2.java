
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
{

             System.out.println("Please roll for your special grade!");
        String[] SpecialGrades = {"Grade 4", "Grade 3", "Grade 2", "Grade 1"};
        int GradeIndex = (int) (Math.random() * SpecialGrades.length);
        String userSpecialGrade = SpecialGrades[GradeIndex];

        switch (userSpecialGrade) {

            case "Grade 4":
                System.out.println("You have rolled a Grade 4! You will receive a power up of a wooden staff!");
                break;
            case "Grade 3":
                System.out.println("You have rolled a Grade 3! You will receive a power up of Straw Doll Technique!");
                break;
            case "Grade 2":
                System.out.println("You have rolled a Grade 2! You will receive a power up of a Divine Dogs!");
                break;
            case "Grade 1":
                System.out.println("You have rolled a Grade 1! You will receive a power up of a Black Flash!");
                break;
        }

        System.out.println("Now roll for your statistics!");

        int userHP = 100;
        int userAttack = (int) (Math.random() * 71) + 10;
        int userDefense = (int) (Math.random() * 71) + 10;
        int userSpeed = (int) (Math.random() * 71) + 10;
        System.out.println("Your attack is " + userAttack + ", your defense is " + userDefense + ", and your speed is " + userSpeed + "." + "With your special grade of " + userSpecialGrade + ", you will have an advantage in battle!");

        System.out.println("Are you happy with these stat? (Yes/No)");
        String choice = scanner.nextLine().trim().toLowerCase();

        if (choice.equals("no")) {
            userAttack = (int) (Math.random() * 71) + 10;
            userDefense = (int) (Math.random() * 71) + 10;
            userSpeed = (int) (Math.random() * 71) + 10;
            System.out.println("Your FINAL stats are attack is " + userAttack + ", your defense is " + userDefense + ", and your speed is " + userSpeed + "." + "With your special grade of " + userSpecialGrade + ", you will have an advantage in battle!");
        } else {
            System.out.println("We will continue to use your initial stats!");
        }

   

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
        System.out.println("Let the battle begin!");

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

        while (userHP > 0 && bossHP > 0) {
            if (userStarts) {
                int userMove = getPlayerAttackChoice(scanner);
                String userMoveName = getMoveName(userMove);
                int userDamage = calculateDamage(userAttack, userDefense, userSpeed, userMove, userHP);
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

                int userMove = getPlayerAttackChoice(scanner);
                String userMoveName = getMoveName(userMove);
                int userDamage = calculateDamage(userAttack, userDefense, userSpeed, userMove, userHP);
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
        }

        if (userHP <= 0 && bossHP <= 0) {
            System.out.println("Both fighters are down! It is a draw!");
        } else if (userHP <= 0) {
            System.out.println("You have been defeated by " + chosenBoss + ".");
        } else {
            System.out.println("You defeated " + chosenBoss + "!");
        }

        System.out.println("Would you like to play again? (Yes/No)");
        scanner.nextLine(); // Consume the newline character left by nextInt()
        String playAgainChoice = scanner.nextLine().trim().toLowerCase();
        if (playAgainChoice.equals("yes")) {
            main(args);
        } else {
            System.out.println("Thank you for playing Jujutsu Kaisen: The Game!");
        }
    }

    public static int getPlayerAttackChoice(Scanner scanner) {
        System.out.println("Select which attack you would like to use:");
        System.out.println("Option 1: Attack with your weapon");
        System.out.println("Option 2: Defend yourself");
        System.out.println("Option 3: Speed attack");

        int choice = scanner.nextInt();
        while (choice < 1 || choice > 3) {
            System.out.println("Please choose a valid option: 1, 2, or 3.");
            choice = scanner.nextInt();
        }

        return choice;
    }

    public static String getMoveName(int move) {
        if (move == 1) {
            return "Attack";
        } else if (move == 2) {
            return "Defense";
        }
        return "Speed";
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

