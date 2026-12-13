package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBTest {

    @Test
    public void testGetInstant19() {
        // Test a normal positive uniqueId19 value
        long uniqueId19 = 1_234_567_890L; // arbitrary positive value
        Instant expected = Instant.ofEpochMilli(uniqueId19 / 1_000_000);
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant should be calculated correctly from uniqueId19", expected, actual);

        // Test that a negative uniqueId19 throws IllegalArgumentException
        long negativeId = -1L;
        try {
            UniqueIdGenerator.getInstant19(negativeId);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            assertEquals("Invalid uniqueId19: must be positive", e.getMessage());
        }
    }
}
