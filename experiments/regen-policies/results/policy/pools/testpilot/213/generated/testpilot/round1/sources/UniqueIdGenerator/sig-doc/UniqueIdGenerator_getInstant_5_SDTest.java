package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.Duration;

public class UniqueIdGenerator_getInstant_5_SDTest {

    @Test
    public void testGetInstant() {
        // Generate a unique id and retrieve the instant it encodes
        long uniqueId = UniqueIdGenerator.getUniqueId();
        Instant extracted = UniqueIdGenerator.getInstant(uniqueId);

        // The extracted instant should be very close to the current time (within 1 second)
        Instant now = Instant.now();
        long diffMillis = Math.abs(Duration.between(extracted, now).toMillis());
        assertTrue("Extracted instant is not within 1 second of now: diff=" + diffMillis + "ms", diffMillis < 1000);

        // Verify that an obviously invalid id causes an IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for invalid unique id");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
