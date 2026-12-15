// The rules of the fight: who goes first, damage, healing and knockouts.
// It does no input. It asks each fighter's controller for a move.
// The controller classes are at the bottom of this file.
class BattleEngine {

    static final int ATTACK = 1;
    static final int DEFENSE = 2;
    static final int SPEED = 3;
    static final int SPECIAL = 4;
    static final int DEFEND_HEAL = 10;

    private final Fighter player;
    private final Fighter boss;
    private final TurnController playerController;
    private final TurnController bossController;
    private boolean playerTurn;

    BattleEngine(Fighter player, TurnController playerController,
            Fighter boss, TurnController bossController) {
        this.player = player;
        this.playerController = playerController;
        this.boss = boss;
        this.bossController = bossController;

        if (player.speed > boss.speed) {
            playerTurn = true;
        } else if (player.speed < boss.speed) {
            playerTurn = false;
        } else {
            playerTurn = Math.random() < 0.5; // tie: random
        }
    }

    boolean isPlayerTurn() {
        return playerTurn;
    }

    boolean isOver() {
        return player.isKnockedOut() || boss.isKnockedOut();
    }

    boolean playerWon() {
        return boss.isKnockedOut();
    }

    // Plays one turn and returns text describing what happened.
    String playTurn() {
        if (isOver()) {
            throw new IllegalStateException("The battle is already over.");
        }

        Fighter attacker = playerTurn ? player : boss;
        Fighter defender = playerTurn ? boss : player;
        TurnController controller = playerTurn ? playerController : bossController;

        int move = controller.chooseMove(attacker);
        if (!attacker.canUse(move)) {
            throw new IllegalStateException(attacker.name + " chose an illegal move: " + move);
        }

        int damage;
        String moveName;
        if (move == SPECIAL) {
            damage = attacker.useSpecial();
            moveName = attacker.specialName;
        } else {
            damage = calculateDamage(attacker.attack, attacker.defense, attacker.speed, move, attacker.getHp());
            moveName = getMoveName(move);
        }

        defender.takeDamage(damage);
        String message = attacker.name + " used " + moveName + " and dealt " + damage + " damage to " + defender.name
                + ".";

        if (move == DEFENSE && attacker.healsOnDefend) {
            int restored = attacker.heal(DEFEND_HEAL);
            message = message + "\n" + attacker.name + " defended and restored " + restored + " HP.";
        }

        if (!isOver()) {
            playerTurn = !playerTurn;
        }
        return message;
    }

    static String getMoveName(int move) {
        if (move == ATTACK) {
            return "Attack";
        } else if (move == DEFENSE) {
            return "Defense";
        }
        return "Speed";
    }

    static int calculateDamage(int attackStat, int defenseStat, int speedStat, int move, int currentHP) {
        int damage;
        if (move == ATTACK) {
            damage = (int) (attackStat * 0.4);
        } else if (move == DEFENSE) {
            damage = (int) (defenseStat * 0.3) + (int) (currentHP * 0.1);
        } else {
            damage = (int) (speedStat * 0.3);
        }

        if (damage < 1) {
            damage = 1;
        }
        return damage;
    }

    // ---------- Who chooses the move ----------

    // Base class: decides which move a fighter uses on its turn.
    // Returns 1 (Attack), 2 (Defense), 3 (Speed) or 4 (Special).
    abstract static class TurnController {
        abstract int chooseMove(Fighter fighter);
    }

    // Chooses a move by asking the player.
    static class HumanTurnController extends TurnController {

        private final MainGameVer2.GameInput input;

        HumanTurnController(MainGameVer2.GameInput input) {
            this.input = input;
        }

        @Override
        int chooseMove(Fighter fighter) {
            System.out.println("Select which attack you would like to use:");
            System.out.println("Option 1: Attack with your weapon");
            System.out.println("Option 2: Defend yourself");
            System.out.println("Option 3: Speed attack");
            if (fighter.specialAvailable) {
                System.out.println("Option 4: " + fighter.specialName + " (one use)");
            }

            while (true) {
                String text = input.readLine().trim();
                try {
                    int move = Integer.parseInt(text);
                    if (fighter.canUse(move)) {
                        return move;
                    }
                } catch (NumberFormatException e) {
                    // not a number, ask again below
                }
                System.out.println("Please choose a valid option shown above.");
            }
        }
    }

    // Chooses a move at random (Attack, Defense or Speed).
    static class ComputerTurnController extends TurnController {

        @Override
        int chooseMove(Fighter fighter) {
            return (int) (Math.random() * 3) + 1;
        }
    }
}
