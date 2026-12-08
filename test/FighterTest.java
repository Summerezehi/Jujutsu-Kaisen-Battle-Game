import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FighterTest {

    private static Fighter newFighter() {
        return new Fighter("Hero", 50, 40, 30, true);
    }

    @Test
    void startsAtFullHp() {
        assertEquals(100, newFighter().getHp(), "New fighter has 100 HP");
        assertFalse(newFighter().isKnockedOut(), "New fighter is not knocked out");
    }

    @Test
    void damageNeverTakesHpBelowZero() {
        Fighter fighter = newFighter();
        fighter.takeDamage(30);
        assertEquals(70, fighter.getHp(), "HP after 30 damage");
        fighter.takeDamage(500);
        assertEquals(0, fighter.getHp(), "HP stops at 0");
        assertTrue(fighter.isKnockedOut(), "0 HP means knocked out");
    }

    @Test
    void healIsCappedAtMaxHp() {
        Fighter fighter = newFighter();
        fighter.takeDamage(5);
        assertEquals(5, fighter.heal(10), "Only 5 HP could be restored");
        assertEquals(100, fighter.getHp(), "HP is capped at 100");
        assertEquals(0, fighter.heal(10), "Nothing restored at full HP");
        assertEquals(100, fighter.getHp(), "HP still 100");
    }

    @Test
    void healRestoresFullAmountWhenThereIsRoom() {
        Fighter fighter = newFighter();
        fighter.takeDamage(40);
        assertEquals(10, fighter.heal(10), "Full 10 restored");
        assertEquals(70, fighter.getHp(), "HP 60 + 10");
    }

    @Test
    void basicMovesAreAlwaysUsableAndUnknownMovesAreNot() {
        Fighter fighter = newFighter();
        assertTrue(fighter.canUse(1), "Attack");
        assertTrue(fighter.canUse(2), "Defense");
        assertTrue(fighter.canUse(3), "Speed");
        assertFalse(fighter.canUse(0), "0 is not a move");
        assertFalse(fighter.canUse(5), "5 is not a move");
    }

    @Test
    void specialPowerIsUsableOnceOnly() {
        Fighter fighter = newFighter();
        assertFalse(fighter.canUse(4), "No special until one is given");
        fighter.giveSpecial("Black Flash", 40);
        assertTrue(fighter.canUse(4), "Special is available once given");
        assertEquals(40, fighter.useSpecial(), "Special deals its fixed damage");
        assertFalse(fighter.canUse(4), "Special is gone after use");
    }
}