package debug.runtime.recording;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for computing payload checksums used to detect divergence during replay.
 */
public final class ChecksumUtil {

    private ChecksumUtil() {
    }

    public static byte[] sha256(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(data);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available on all Java platforms.
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}

