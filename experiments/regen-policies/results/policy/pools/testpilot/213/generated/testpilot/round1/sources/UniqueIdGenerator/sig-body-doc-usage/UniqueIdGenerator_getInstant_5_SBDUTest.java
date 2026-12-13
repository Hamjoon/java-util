package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBDUTest {

    @Test
    public void testGetInstant() {
        // ----- Normal case -------------------------------------------------
        // Choose a deterministic uniqueId. The algorithm divides by 100_000 to get epoch ms.
        long uniqueId = 1622548800123456L; // arbitrary positive value
        Instant expected = Instant.ofEpochMilli(uniqueId / 100_000L);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant derived from uniqueId does not match expected value", expected, actual);

        // ----- Edge case: negative id should throw IllegalArgumentException -----
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            // Expected exception – optionally verify the message
            assertEquals("Invalid uniqueId: must be positive", e.getMessage());
        }
    }
}
