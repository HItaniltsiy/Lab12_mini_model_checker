package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void positiveStockStartsIdle() {
        assertMachine(new GumballMachine(3), IDLE, 3, 0);
    }

    @Test
    void zeroStockStartsSoldOut() {
        assertMachine(new GumballMachine(0), SOLD_OUT, 0, 0);
    }

    @Test
    void idleAcceptsCoin() {
        var machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void idleIgnoresEject() {
        var machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleIgnoresCrank() {
        var machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleRefillAddsStock() {
        var machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 5, 0);
    }

    @Test
    void readyRejectsExtraCoin() {
        var machine = readyMachine(3);
        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void readyReturnsCoin() {
        var machine = readyMachine(3);
        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void readyCrankWithStockLeftReturnsToIdle() {
        var machine = readyMachine(3);
        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 2, 1);
    }

    @Test
    void readyCrankWithLastGumballSellsOut() {
        var machine = readyMachine(1);
        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test
    void readyRefillKeepsReadyState() {
        var machine = readyMachine(3);
        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 5, 0);
    }

    @Test
    void soldOutRejectsCoin() {
        var machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutIgnoresEject() {
        var machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutIgnoresCrank() {
        var machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefillReturnsToIdle() {
        var machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test
    void nonPositiveRefillLeavesMachineUnchanged() {
        assertInvalidRefill(new GumballMachine(3), IDLE, 3, false);
        assertInvalidRefill(readyMachine(3), READY, 3, true);
        assertInvalidRefill(new GumballMachine(0), SOLD_OUT, 0, false);
    }

    @Test
    void dispensingLastGumballClearsCoin() {
        var machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertFalse(machine.hasCoin(), "Selling the last gumball consumes the coin");
    }

    private static GumballMachine readyMachine(int stock) {
        var machine = new GumballMachine(stock);
        assertTrue(machine.insertCoin());
        return machine;
    }

    private static void assertMachine(GumballMachine machine, GumballMachine.State state,
                                      int stock, int dispensed) {
        assertEquals(state, machine.getState());
        assertEquals(stock, machine.getGumballs());
        assertEquals(dispensed, machine.getDispensed());
    }

    private static void assertInvalidRefill(GumballMachine machine, GumballMachine.State state,
                                            int stock, boolean hasCoin) {
        assertFalse(machine.refill(0));
        assertMachine(machine, state, stock, 0);
        assertEquals(hasCoin, machine.hasCoin());

        assertFalse(machine.refill(-1));
        assertMachine(machine, state, stock, 0);
        assertEquals(hasCoin, machine.hasCoin());
    }
}
