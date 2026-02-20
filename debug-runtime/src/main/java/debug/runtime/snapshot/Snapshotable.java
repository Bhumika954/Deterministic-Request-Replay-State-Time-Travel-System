package debug.runtime.snapshot;

/**
 * Components that want to participate in deterministic time-travel must implement this
 * interface so that their internal state can be snapshotted and restored.
 *
 * Implementations are responsible for versioning their own snapshot format if needed.
 */
public interface Snapshotable {

    /**
     * Globally unique identifier for this component within a service.
     */
    String componentId();

    /**
     * Capture the current state of this component as an opaque byte array.
     */
    byte[] snapshot();

    /**
     * Restore this component's state from the previously captured snapshot bytes.
     */
    void restore(byte[] snapshot);
}

