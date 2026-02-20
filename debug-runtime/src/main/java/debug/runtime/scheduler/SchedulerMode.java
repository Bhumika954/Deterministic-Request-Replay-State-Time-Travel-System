package debug.runtime.scheduler;

/**
 * Controls whether the logical scheduler is running in normal live mode
 * or enforcing a pre-recorded schedule for deterministic replay.
 */
public enum SchedulerMode {
    LIVE,
    REPLAY
}

