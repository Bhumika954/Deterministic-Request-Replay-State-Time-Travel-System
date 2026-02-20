package debug.runtime.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Coordinates slot permissions during REPLAY mode. For each trace, execution for a given
 * logical slot will block until that slot has been permitted via {@link #advance(String, long)}.
 */
@Component
public class ReplayBarrier {

    private static final Logger log = LoggerFactory.getLogger(ReplayBarrier.class);

    private static final class TraceBarrier {
        final Lock lock = new ReentrantLock();
        final Condition condition = lock.newCondition();
        long allowedSlot = 0L;
    }

    private final Map<String, TraceBarrier> barriers = new ConcurrentHashMap<>();

    /**
     * Block until the given slot is allowed for the specified trace.
     */
    public void await(String traceId, long slot) throws InterruptedException {
        TraceBarrier barrier = barriers.computeIfAbsent(traceId, id -> new TraceBarrier());
        barrier.lock.lock();
        try {
            while (slot > barrier.allowedSlot) {
                barrier.condition.await();
            }
        } finally {
            barrier.lock.unlock();
        }
    }

    /**
     * Advance the allowed slot for the given trace and wake waiting threads.
     */
    public void advance(String traceId, long newAllowedSlot) {
        TraceBarrier barrier = barriers.computeIfAbsent(traceId, id -> new TraceBarrier());
        barrier.lock.lock();
        try {
            if (newAllowedSlot > barrier.allowedSlot) {
                barrier.allowedSlot = newAllowedSlot;
                barrier.condition.signalAll();
            }
        } finally {
            barrier.lock.unlock();
        }
    }

    /**
     * For tests and observability.
     */
    public long getAllowedSlot(String traceId) {
        TraceBarrier barrier = barriers.get(traceId);
        return barrier == null ? 0L : barrier.allowedSlot;
    }
}

