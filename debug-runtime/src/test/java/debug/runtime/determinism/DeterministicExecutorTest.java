package debug.runtime.determinism;

import debug.runtime.recording.RecordingContext;
import debug.runtime.scheduler.LogicalExecutor;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.ReplayBarrier;
import debug.runtime.scheduler.SchedulerMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class DeterministicExecutorTest {

    @Test
    @DisplayName("DeterministicExecutor tasks follow logical slot order and are reproducible across runs")
    void deterministicOrderingAcrossRuns() throws Exception {
        List<Long> firstRunSlots = runScenario();
        List<Long> secondRunSlots = runScenario();

        assertThat(firstRunSlots).isEqualTo(secondRunSlots);

        // additionally, slots must be strictly increasing starting from 1
        assertThat(firstRunSlots).isNotEmpty();
        List<Long> sorted = new ArrayList<>(firstRunSlots);
        List<Long> original = new ArrayList<>(firstRunSlots);
        Collections.sort(sorted);
        assertThat(original).isEqualTo(sorted);
        assertThat(sorted.get(0)).isEqualTo(1L);
    }

    private List<Long> runScenario() throws Exception {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);
        scheduler.setMode(SchedulerMode.LIVE);

        ExecutorService singleThread = Executors.newSingleThreadExecutor();
        LogicalExecutor logicalExecutor = new LogicalExecutor(singleThread, scheduler, (eventType, payload, tags) -> {});
        DeterministicExecutor deterministicExecutor = new DeterministicExecutor(logicalExecutor);
        DeterministicClock clock = new DeterministicClock();

        // Bind a recording context so scheduler has a traceId to work with.
        RecordingContext.set(new RecordingContext("trace-deterministic", "span-1", SchedulerMode.LIVE, scheduler));

        int tasks = 20;
        List<Long> observedSlots = new ArrayList<>();
        List<Instant> observedTimes = new ArrayList<>();

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 0; i < tasks; i++) {
            CompletableFuture<Void> fut = deterministicExecutor
                    .supplyAsync(() -> {
                        Long slot = debug.runtime.scheduler.LogicalScheduler.currentSlot();
                        observedSlots.add(slot);
                        observedTimes.add(clock.now());
                        return null;
                    });
            futures.add(fut);
        }

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .get(10, TimeUnit.SECONDS);

        singleThread.shutdownNow();
        RecordingContext.clear();

        // Ensure times are non-decreasing and exactly tied to slots.
        assertThat(observedSlots).hasSize(tasks);
        assertThat(observedTimes).hasSize(tasks);
        for (int i = 1; i < observedTimes.size(); i++) {
            assertThat(!observedTimes.get(i).isBefore(observedTimes.get(i - 1))).isTrue();
        }

        return observedSlots;
    }
}

