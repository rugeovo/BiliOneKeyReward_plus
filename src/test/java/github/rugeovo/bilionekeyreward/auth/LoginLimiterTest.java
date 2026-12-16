package github.rugeovo.bilionekeyreward.auth;

import github.rugeovo.bilionekeyreward.config.LoginLimits;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginLimiterTest {
    private final LoginLimiter limiter = new LoginLimiter();
    private final LoginLimits limits = new LoginLimits();
    private final UUID id = UUID.randomUUID();

    private void generate(UUID player, long time) {
        assertNull(limiter.acquireQr(player, time, limits));
        limiter.release(player);
    }

    @Test void cooldownFollowsUuidAcrossViewsAndReconnects() {
        generate(id, 0);
        var reconnect = UUID.fromString(id.toString());
        assertEquals("cooldown", limiter.denial(reconnect, 4999, limits));
        assertNull(limiter.denial(reconnect, 5000, limits));
        generate(reconnect, 5000);
    }

    @Test void blockDoesNotSlideOnRepeatedDenialsOrPreventPolling() {
        for (int i = 0; i < 6; i++) generate(id, i * 5000L);
        assertEquals("blocked", limiter.acquireQr(id, 30000, limits));
        assertTrue(limiter.acquirePoll(id, limits));
        limiter.release(id);
        limiter.cleanup(89000, limits);
        assertEquals("blocked", limiter.acquireQr(id, 89999, limits));
        generate(id, 90000);
    }

    @Test void rollingWindowsExpireAtTheirExactBoundary() {
        for (int i = 0; i < 6; i++) generate(id, i * 5000L);
        generate(id, 60000);
        for (int i = 0; i < 4; i++) generate(UUID.randomUUID(), 60500);
        var next = UUID.randomUUID();
        assertEquals("overloaded", limiter.acquireQr(next, 60999, limits));
        generate(next, 61000);
    }

    @Test void pendingRequestOutlivesMenuAndFailedRequestStillCostsQuota() {
        assertNull(limiter.acquireQr(id, 0, limits));
        limiter.cleanup(65000, limits);
        assertEquals("busy", limiter.acquireQr(id, 65000, limits));
        assertFalse(limiter.acquirePoll(id, limits));
        limiter.release(id);
        generate(id, 65001);
        assertEquals("cooldown", limiter.acquireQr(id, 65002, limits));
    }

    @Test void pollingSharesConcurrencyButDoesNotConsumeQrQuota() {
        for (int i = 0; i < 9; i++) assertTrue(limiter.acquirePoll(UUID.randomUUID(), limits));
        assertTrue(limiter.acquirePoll(id, limits));
        assertFalse(limiter.acquirePoll(UUID.randomUUID(), limits));
        assertEquals("overloaded", limiter.acquireQr(UUID.randomUUID(), 0, limits));
        limiter.release(id);
        generate(id, 1);
    }

    @Test void cleanupPreservesLongCooldownAndReloadKeepsHistory() {
        generate(id, 0);
        var changed = new LoginLimits(120, 6, 5, 10, 60);
        limiter.cleanup(61000, changed);
        assertEquals("cooldown", limiter.acquireQr(id, 119999, changed));
        assertNull(limiter.acquireQr(id, 120000, changed));
    }
}
