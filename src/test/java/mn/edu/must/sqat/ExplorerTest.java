package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private record Event(String name, Consumer<GumballMachine> apply) {}

    private static final List<Event> EVENTS = List.of(
            new Event("insertCoin", GumballMachine::insertCoin),
            new Event("ejectCoin", GumballMachine::ejectCoin),
            new Event("turnCrank", GumballMachine::turnCrank),
            new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void invariantsHoldForAllSequencesThroughDepthFive() {
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0, combinations = 1; depth <= 5; depth++, combinations *= EVENTS.size()) {
            for (int initialStock : new int[] {0, 1, 3}) {
                for (int code = 0; code < combinations; code++) {
                    var machine = new GumballMachine(initialStock);
                    var sequence = new ArrayList<String>(depth);
                    for (int step = 0, digit = combinations / EVENTS.size(); step < depth;
                         step++, digit /= EVENTS.size()) {
                        Event event = EVENTS.get(code / digit % EVENTS.size());
                        event.apply().accept(machine);
                        sequence.add(event.name());
                    }
                    checked++;
                    var broken = violatedInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial stock=" + initialStock + ", sequence=" + sequence
                                    + ", violated=" + broken;
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(0, violations, shortest);
    }

    private static List<String> violatedInvariants(GumballMachine machine) {
        var broken = new ArrayList<String>();
        if (machine.getGumballs() < 0) {
            broken.add("I1");
        }
        if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) {
            broken.add("I2");
        }
        if (machine.hasCoin() != (machine.getState() == READY)) {
            broken.add("I3");
        }
        return broken;
    }
}
