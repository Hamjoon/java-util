package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link UniqueIdGenerator#getInstant19(long)}.
 */
public class UniqueIdGenerator_getInstant19_6_SDTest {

    @Test
    public void testGetInstant19() {
        // Capture the time window surrounding the ID generation.
        Instant before = Instant.now();
        long uniqueId19 = UniqueIdGenerator.getUniqueId19();
        Instant after = Instant.now();

        // Extract the instant from the generated ID.
        Instant extracted = UniqueIdGenerator.getInstant19(uniqueId19);

        // The extracted instant must lie within the captured window.
        assertFalse("Extracted instant is before the generation window", extracted.isBefore(before));
        assertFalse("Extracted instant is after the generation window", extracted.isAfter(after));

        // Verify that an obviously invalid ID causes an IllegalArgumentException.
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for an invalid uniqueId19");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
