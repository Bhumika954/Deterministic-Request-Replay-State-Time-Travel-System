package debug.replay.maintenance;

import debug.runtime.replay.ReplaySession;
import debug.runtime.replay.ReplaySessionRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.Map;

/**
 * Simplified maintenance scheduler for demo mode.
 *
 * - Cleans up in-memory replay sessions
 * - Does NOT touch database snapshots (Flyway disabled)
 *
 * This keeps the system stable for demo/interview purposes.
 */
@Component
public class ReplayMaintenanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReplayMaintenanceScheduler.class);

    private final ReplaySessionRegistry sessionRegistry;

    // Clear sessions periodically (demo-safe behavior)
    private static final Duration SESSION_TTL = Duration.ofMinutes(30);

    public ReplayMaintenanceScheduler(ReplaySessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @Scheduled(fixedDelayString = "${replay.maintenance.interval-ms:300000}")
    public void cleanup() {
        cleanupSessions();
    }

    @SuppressWarnings("unchecked")
    private void cleanupSessions() {
        try {
            Field f = ReplaySessionRegistry.class.getDeclaredField("sessions");
            f.setAccessible(true);
            Map<String, ReplaySession> map =
                    (Map<String, ReplaySession>) f.get(sessionRegistry);

            if (map == null || map.isEmpty()) {
                return;
            }

            int count = map.size();

            for (String sessionId : map.keySet()) {
                sessionRegistry.remove(sessionId);
            }

            log.info("ReplayMaintenanceScheduler: cleared {} replay sessions (demo mode)", count);

        } catch (Exception e) {
            log.warn("ReplayMaintenanceScheduler: failed to cleanup sessions", e);
        }
    }
}
