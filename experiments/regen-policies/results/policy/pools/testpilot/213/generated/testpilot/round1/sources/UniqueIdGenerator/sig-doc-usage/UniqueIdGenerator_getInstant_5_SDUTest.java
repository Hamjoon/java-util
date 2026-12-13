package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.Duration;

public class UniqueIdGenerator_getInstant_5_SDUTest {

    @Test
    public void testGetInstant() {
        // Generate a valid unique ID and extract its Instant
        long validId = UniqueIdGenerator.getUniqueId();
        Instant extracted = UniqueIdGenerator.getInstant(validId);

        // The extracted instant should be very close to the current time (within 100 ms)
        Instant now = Instant.now();
        long diffMillis = Math.abs(Duration.between(now, extracted).toMillis());
        assertTrue("Extracted instant differs from now by " + diffMillis + " ms, which exceeds tolerance",
                diffMillis < 100);

        // Verify that an obviously malformed ID causes an IllegalArgumentException
        long malformedId = 123L; // far too short to be a valid UniqueIdGenerator ID
        try {
            UniqueIdGenerator.getInstant(malformedId);
            fail("Expected IllegalArgumentException for malformed ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
