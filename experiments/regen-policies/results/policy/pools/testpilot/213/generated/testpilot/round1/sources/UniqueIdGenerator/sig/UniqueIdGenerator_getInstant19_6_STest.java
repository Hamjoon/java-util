package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.Duration;

/**
 * Tests for {@link UniqueIdGenerator#getInstant19(long)}.
 */
public class UniqueIdGenerator_getInstant19_6_STest {

    @Test
    public void testGetInstant19() {
        // Generate a new 19‑digit unique id using the library under test.
        long uniqueId = UniqueIdGenerator.getUniqueId19();

        // Convert the id back to an Instant.
        Instant extracted = UniqueIdGenerator.getInstant19(uniqueId);

        // The extracted instant should be very close to the current time.
        // Allow a small window (2 seconds) to accommodate test execution time.
        Instant now = Instant.now();

        // extracted must not be in the future.
        assertFalse("Extracted instant is after the current time", extracted.isAfter(now));

        // extracted must not be older than 2 seconds.
        Duration age = Duration.between(extracted, now);
        assertTrue("Extracted instant is older than 2 seconds", age.getSeconds() <= 2);
    }
}
