package debug.runtime.scheduler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class LogicalSchedulerTest {

    @Test
    @DisplayName("slots for the same trace are strictly increasing")
    void slotsIncreaseForSameTrace() {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);

        long s1 = scheduler.acquireSlot("trace-1");
        long s2 = scheduler.acquireSlot("trace-1");
        long s3 = scheduler.acquireSlot("trace-1");

        assertThat(s1).isEqualTo(1L);
        assertThat(s2).isEqualTo(2L);
        assertThat(s3).isEqualTo(3L);
    }

    @Test
    @DisplayName("slots for different traces do not interfere")
    void slotsIndependentPerTrace() {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);

        long t1s1 = scheduler.acquireSlot("trace-A");
        long t1s2 = scheduler.acquireSlot("trace-A");

        long t2s1 = scheduler.acquireSlot("trace-B");
        long t2s2 = scheduler.acquireSlot("trace-B");

        assertThat(t1s1).isEqualTo(1L);
        assertThat(t1s2).isEqualTo(2L);
        assertThat(t2s1).isEqualTo(1L);
        assertThat(t2s2).isEqualTo(2L);
    }

    @Test
    @DisplayName("concurrent acquireSlot does not produce duplicates for the same trace")
    void concurrentAcquireNoDuplicates() throws InterruptedException, ExecutionException, TimeoutException {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);

        int threads = 16;
        int invocations = 200;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Callable<Long>> tasks = new ArrayList<>();
        for (int i = 0; i < invocations; i++) {
            tasks.add(() -> scheduler.acquireSlot("trace-concurrent"));
        }

        List<Future<Long>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        List<Long> slots = new ArrayList<>();
        for (Future<Long> future : futures) {
            slots.add(future.get(5, TimeUnit.SECONDS));
        }

        // All slots must be between 1 and invocations, with no duplicates.
        Set<Long> unique = slots.stream().collect(Collectors.toSet());
        assertThat(unique).hasSize(invocations);

        List<Long> sorted = new ArrayList<>(unique);
        Collections.sort(sorted);
        assertThat(sorted.get(0)).isEqualTo(1L);
        assertThat(sorted.get(sorted.size() - 1)).isEqualTo((long) invocations);
    }
}

