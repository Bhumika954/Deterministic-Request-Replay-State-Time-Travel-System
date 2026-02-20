package debug.runtime.scheduler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class ReplayBarrierTest {

    @Test
    @DisplayName("task blocks in REPLAY mode until expected slot is released")
    void taskBlocksUntilSlotReleased() throws InterruptedException {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);
        scheduler.setMode(SchedulerMode.REPLAY);

        String traceId = "trace-replay";
        CountDownLatch startedLatch = new CountDownLatch(1);
        CountDownLatch finishedLatch = new CountDownLatch(1);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            startedLatch.countDown();
            // This acquire should block until slot 1 is allowed.
            long slot = scheduler.acquireSlot(traceId);
            finishedLatch.countDown();
        });

        // Wait for task to start and block.
        assertThat(startedLatch.await(2, TimeUnit.SECONDS)).isTrue();
        assertThat(finishedLatch.await(500, TimeUnit.MILLISECONDS)).isFalse();

        // Now release slot 1.
        barrier.advance(traceId, 1L);

        assertThat(finishedLatch.await(2, TimeUnit.SECONDS)).isTrue();
        executor.shutdownNow();
    }

    @Test
    @DisplayName("releasing lower slot does not unblock higher slots")
    void releasingLowerSlotDoesNotUnblockHigher() throws InterruptedException {
        ReplayBarrier barrier = new ReplayBarrier();
        LogicalScheduler scheduler = new LogicalScheduler(barrier);
        scheduler.setMode(SchedulerMode.REPLAY);

        String traceId = "trace-ordering";

        CountDownLatch slot1Started = new CountDownLatch(1);
        CountDownLatch slot2Started = new CountDownLatch(1);
        CountDownLatch slot1Finished = new CountDownLatch(1);
        CountDownLatch slot2Finished = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            slot1Started.countDown();
            long slot = scheduler.acquireSlot(traceId); // slot 1
            slot1Finished.countDown();
        });

        executor.submit(() -> {
            slot2Started.countDown();
            long slot = scheduler.acquireSlot(traceId); // slot 2
            slot2Finished.countDown();
        });

        assertThat(slot1Started.await(2, TimeUnit.SECONDS)).isTrue();
        assertThat(slot2Started.await(2, TimeUnit.SECONDS)).isTrue();

        // Initially both should be blocked.
        assertThat(slot1Finished.await(500, TimeUnit.MILLISECONDS)).isFalse();
        assertThat(slot2Finished.await(500, TimeUnit.MILLISECONDS)).isFalse();

        // Release slot 1 only: slot 1 thread should complete, slot 2 should remain blocked.
        barrier.advance(traceId, 1L);

        assertThat(slot1Finished.await(2, TimeUnit.SECONDS)).isTrue();
        assertThat(slot2Finished.await(500, TimeUnit.MILLISECONDS)).isFalse();

        // Now release slot 2.
        barrier.advance(traceId, 2L);
        assertThat(slot2Finished.await(2, TimeUnit.SECONDS)).isTrue();

        executor.shutdownNow();
    }
}

