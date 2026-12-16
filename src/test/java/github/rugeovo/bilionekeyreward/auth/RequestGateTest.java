package github.rugeovo.bilionekeyreward.auth;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RequestGateTest {
    @Test void refreshRejectsStaleRequests() {
        var gate = new RequestGate();
        int first = gate.refresh();
        int next = gate.refresh();
        assertFalse(gate.current(first));
        assertTrue(gate.current(next));
    }

    @Test void closingOneViewOnlyInvalidatesItsOwnRequests() {
        var alice = new RequestGate();
        var bob = new RequestGate();
        int a = alice.refresh();
        int b = bob.refresh();
        alice.invalidate();
        assertFalse(alice.current(a));
        assertTrue(bob.current(b));
    }
}
