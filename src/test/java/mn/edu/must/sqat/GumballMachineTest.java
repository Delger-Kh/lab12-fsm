package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (эхлэлийн 2 + 13 + refill(n<=0) 1 = 16).
 * Тест бүр: тухайн төлөвт хүргэх богино бэлтгэл -> event -> assert
 * (очих төлөв, буцаах утга, үлдэгдэл gumballs, dispensed).
 */
class GumballMachineTest {

    // ---------- Бэлтгэл: машиныг шаардлагатай төлөвт хүргэх ----------

    /** IDLE төлөвт, gumballs бохьтой машин. */
    private GumballMachine idle(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    /** READY төлөвт (зоос орсон), gumballs бохьтой машин. */
    private GumballMachine ready(int gumballs) {
        GumballMachine m = idle(gumballs);
        m.insertCoin();
        assertEquals(State.READY, m.getState());
        return m;
    }

    /** SOLD_OUT төлөвт, 0 бохьтой машин. */
    private GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    // ---------- Эхлэлийн шилжилтүүд (2) ----------

    @Test
    void init01_new_withGumballs_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init02_new_withZero_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE (4) ----------

    @Test
    void t01_idle_insertCoin_goesToReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refillPositive_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- READY (5) ----------

    @Test
    void t05_ready_insertCoin_ignoredExtraCoinReturned() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t06_ready_ejectCoin_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t07_ready_turnCrank_moreThanOne_goesToIdle() {
        GumballMachine m = ready(3);              // guard: gumballs > 1
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrank_lastOne_goesToSoldOut() {
        GumballMachine m = ready(1);              // guard: gumballs == 1
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refillPositive_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    void t10_soldOut_insertCoin_coinReturned() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refillPositive_goesToIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- refill(n <= 0): дурын төлөвт өөрчлөлтгүй (хүснэгтийн тусдаа мөр) ----------

    @Test
    void t14_any_refillNonPositive_noChange() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- Хэсэг D: регресс тест (checker-ийн хамгийн богино сөрөг жишээ) ----------

    /**
     * Сөрөг жишээ (results/checker-bug.txt): эхний бохь = 1, [insertCoin, turnCrank].
     * Сүүлийн бохь гарсны дараа SOLD_OUT болох ёстой бөгөөд зоос "хадгалагдаж" үлдэх
     * ёсгүй: I3 (hasCoin <=> state == READY).
     */
    @Test
    void regression_start1_insertCoin_turnCrank_soldOutWithoutCoin() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin(), "I3: hasCoin must be false in SOLD_OUT");
    }
}
