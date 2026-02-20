package debug.runtime.replay;

/**
 * Thrown when replayed execution diverges from the recorded event stream.
 */
public class ReplayDivergenceException extends RuntimeException {

    private final String expectedEventId;
    private final String actualEventId;
    private final String expectedChecksumHex;
    private final String actualChecksumHex;

    public ReplayDivergenceException(String message,
                                     String expectedEventId,
                                     String actualEventId,
                                     String expectedChecksumHex,
                                     String actualChecksumHex) {
        super(message);
        this.expectedEventId = expectedEventId;
        this.actualEventId = actualEventId;
        this.expectedChecksumHex = expectedChecksumHex;
        this.actualChecksumHex = actualChecksumHex;
    }

    public String getExpectedEventId() {
        return expectedEventId;
    }

    public String getActualEventId() {
        return actualEventId;
    }

    public String getExpectedChecksumHex() {
        return expectedChecksumHex;
    }

    public String getActualChecksumHex() {
        return actualChecksumHex;
    }
}

