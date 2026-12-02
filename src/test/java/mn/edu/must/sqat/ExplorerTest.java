package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: Мини bounded model checker.
 * 4 event-ийн гүн 0..5 хүртэлх БҮХ дарааллыг, эхний бохь 0, 1, 3 гэсэн
 * гурван эхлэлээс ажиллуулж, дараалал бүрийн дараа I1–I3 инвариантыг шалгана.
 * Гүнийг 0, 1, 2, ... гэж ӨСГӨЖ хайдаг (iterative deepening) тул анх олдсон
 * зөрчил нь хамгийн БОГИНО сөрөг жишээ болно.
 */
class ExplorerTest {

    /** Машинд өгч болох 4 event. */
    enum Event {
        INSERT_COIN("insertCoin"),
        EJECT_COIN("ejectCoin"),
        TURN_CRANK("turnCrank"),
        REFILL_2("refill(2)");

        final String label;
        Event(String label) { this.label = label; }

        void apply(GumballMachine m) {
            switch (this) {
                case INSERT_COIN -> m.insertCoin();
                case EJECT_COIN  -> m.ejectCoin();
                case TURN_CRANK  -> m.turnCrank();
                case REFILL_2    -> m.refill(2);
            }
        }
    }

    static final int MAX_DEPTH = 5;
    static final int[] STARTS = {0, 1, 3};

    /** Зөрчигдсөн инвариантуудын нэрс (хоосон бол зөрчилгүй). Гаралтыг ASCII-аар хэвлэнэ (PowerShell-ийн кодчлолоос болж кирилл эвдрэхгүйн тулд). */
    static List<String> violatedInvariants(GumballMachine m) {
        List<String> broken = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) broken.add("I1 (gumballs >= 0)");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0))
            broken.add("I2 (state == SOLD_OUT <=> gumballs == 0)");
        if (m.hasCoin() != (m.getState() == State.READY))
            broken.add("I3 (hasCoin <=> state == READY)");
        return broken;
    }

    /** number-ийг 4-тын тооллын системээр задлаад depth урттай event дараалал болгоно. */
    static Event[] sequence(int number, int depth) {
        Event[] all = Event.values();
        Event[] seq = new Event[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = all[number % all.length];
            number /= all.length;
        }
        return seq;
    }

    static String describe(Event[] seq) {
        if (seq.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(seq[i].label);
        }
        return sb.append("]").toString();
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {           // iterative deepening
            int perDepth = (int) Math.pow(Event.values().length, depth);
            int depthChecked = 0, depthViolations = 0;
            for (int start : STARTS) {
                for (int n = 0; n < perDepth; n++) {
                    Event[] seq = sequence(n, depth);
                    GumballMachine m = new GumballMachine(start);
                    for (Event e : seq) e.apply(m);
                    checked++;
                    depthChecked++;

                    List<String> broken = violatedInvariants(m);
                    if (!broken.isEmpty()) {
                        violations++;
                        depthViolations++;
                        if (shortest == null) {                       // эхнийх = хамгийн богино
                            shortest = "start gumballs = " + start
                                    + ", sequence = " + describe(seq)
                                    + " (length " + depth + ")"
                                    + ", final: state=" + m.getState()
                                    + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs()
                                    + ", violated: " + String.join(", ", broken);
                        }
                    }
                }
            }
            System.out.printf("[checker] depth %d: %d sequences checked, %d violating%n",
                    depth, depthChecked, depthViolations);
        }

        System.out.println("[checker] TOTAL sequences checked: " + checked
                + " (" + (checked - STARTS.length) + " without the empty sequence)");
        System.out.println("[checker] Violating sequences: " + violations);
        System.out.println("[checker] Shortest counterexample: "
                + (shortest == null ? "none - no violations up to depth " + MAX_DEPTH : shortest));

        assertEquals(4095, checked, "Not all sequences were checked");
        assertEquals(0, violations, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
