package debug.runtime.replay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory registry for active {@link ReplaySession}s.
 *
 * The control-plane will manage lifecycle (start, lookup, cleanup).
 */
@Component
public class ReplaySessionRegistry {

    private static final Logger log = LoggerFactory.getLogger(ReplaySessionRegistry.class);

    private final Map<String, ReplaySession> sessions = new ConcurrentHashMap<>();

    public void register(ReplaySession session) {
        sessions.put(session.getSessionId(), session);
        log.info("Registered replay sessionId={} traceId={}", session.getSessionId(), session.getTraceId());
    }

    public ReplaySession get(String sessionId) {
        return sessions.get(sessionId);
    }

    public ReplaySession remove(String sessionId) {
        ReplaySession removed = sessions.remove(sessionId);
        if (removed != null) {
            log.info("Removed replay sessionId={} traceId={}", removed.getSessionId(), removed.getTraceId());
        }
        return removed;
    }
}

