// One fighter (the player or a boss). It keeps its own HP and stats.
class Fighter {

    static final int MAX_HP = 100;

    final String name;
    final int attack;
    final int defense;
    final int speed;
    final boolean healsOnDefend;   // true for the player, false for bosses

    private int hp = MAX_HP;

    String specialName = "";
    int specialDamage = 0;
    boolean specialAvailable = false;

    Fighter(String name, int attack, int defense, int speed, boolean healsOnDefend) {
        this.name = name;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.healsOnDefend = healsOnDefend;
    }

    int getHp() {
        return hp;
    }

    boolean isKnockedOut() {
        return hp <= 0;
    }

    // HP never goes below 0.
    void takeDamage(int amount) {
        hp = hp - amount;
        if (hp < 0) {
            hp = 0;
        }
    }

    // HP never goes above 100. Returns how much HP was actually gained.
    int heal(int amount) {
        int before = hp;
        hp = hp + amount;
        if (hp > MAX_HP) {
            hp = MAX_HP;
        }
        return hp - before;
    }

    void giveSpecial(String name, int damage) {
        specialName = name;
        specialDamage = damage;
        specialAvailable = true;
    }

    // Uses up the special power and returns its damage.
    int useSpecial() {
        specialAvailable = false;
        return specialDamage;
    }

    // Moves 1-3 can always be used. Move 4 (special) only while it is unused.
    boolean canUse(int move) {
        if (move >= 1 && move <= 3) {
            return true;
        }
        return move == 4 && specialAvailable;
    }
}