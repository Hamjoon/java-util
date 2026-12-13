package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBDTest {

    @Test
    public void testGetInstant19() {
        // Normal case: positive uniqueId19 should be converted to an Instant
        long uniqueId19 = 1_234_567_890_123L;               // arbitrary positive value
        long expectedMillis = uniqueId19 / 1_000_000L;      // conversion used by the method
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);
        Instant actualInstant = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant derived from uniqueId19 is incorrect", expectedInstant, actualInstant);

        // Edge case: zero should map to the epoch instant
        assertEquals(Instant.EPOCH, UniqueIdGenerator.getInstant19(0L));

        // Exception case: negative uniqueId19 must throw IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertEquals("Invalid uniqueId19: must be positive", e.getMessage());
        }
    }
}
