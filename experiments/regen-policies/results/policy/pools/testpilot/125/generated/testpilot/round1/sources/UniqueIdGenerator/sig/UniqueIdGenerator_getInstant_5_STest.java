package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.Duration;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 */
public class UniqueIdGenerator_getInstant_5_STest {

    @Test
    public void testGetInstant() {
        // Generate a unique id using the public API.
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Extract the Instant from the generated id.
        Instant extracted = UniqueIdGenerator.getInstant(uniqueId);

        // The extracted instant should be very close to the current time.
        Instant now = Instant.now();

        long diffMillis = Math.abs(Duration.between(extracted, now).toMillis());

        // Allow a small window for execution delay (1 second).
        assertTrue("Extracted instant differs from now by " + diffMillis + " ms, which exceeds the tolerance",
                diffMillis < 1000);
    }
}
