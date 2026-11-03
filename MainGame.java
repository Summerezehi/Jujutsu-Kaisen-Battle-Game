
import java.util.Scanner;

public class MainGame {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Hello and welcome to Jujutsu Kaisen: The Game!");

        System.out.println("What is your sorcerer name?");

        String userSorcererName = scanner.nextLine();
        if (userSorcererName.trim().isEmpty()) {
            System.out.println("Please enter a valid first name.");
            userSorcererName = scanner.nextLine();
        }

        System.out.println("Now roll for your statistics!");

        int userAttack = (int) (Math.random() * 71) + 10;
        int userDefense = (int) (Math.random() * 71) + 10;
        int userSpeed = (int) (Math.random() * 71) + 10;
        System.out.println("Your attack is " + userAttack + ", your defense is " + userDefense + ", and your speed is " + userSpeed + ".");

        System.out.println("Are you happy with these stat? (Yes/No)");

        String choice = scanner.nextLine().trim().toLowerCase();

        if (choice.equals("no")) {

            userAttack = (int) (Math.random() * 71) + 10;
            userDefense = (int) (Math.random() * 71) + 10;
            userSpeed = (int) (Math.random() * 71) + 10;
            System.out.println("Your FINAL stats are attack is " + userAttack + ", your defense is " + userDefense + ", and your speed is " + userSpeed + ".");

        } else {
            System.out.println("We will continue to use your initial stats!");
        }

        String[] bossNames = {"Sukuna", "Mahito", "Jogo"};

        int bossIndex = (int) (Math.random() * bossNames.length);

        String chosenBoss = bossNames[bossIndex];

        int bossAttack = 0;
        int bossDefense = 0;
        int bossSpeed = 0;

        switch (chosenBoss) {
            case "Sukuna":
                bossAttack = 85;
                bossDefense = 90;
                bossSpeed = 80;
                break;

            case "Mahito":
                bossAttack = 65;
                bossDefense = 70;
                bossSpeed = 60;
                break;

            case "Jogo":
                bossAttack = 44;
                bossDefense = 53;
                bossSpeed = 55;
                break;

        }

        System.out.println("The enemy you will face is " + chosenBoss + "!");

        System.out.println(chosenBoss + "'s Statistics are: Attack: " + bossAttack + ", Defense: " + bossDefense + ", Speed: " + bossSpeed);

        System.out.println("Let the battle begin!");

    }

}
