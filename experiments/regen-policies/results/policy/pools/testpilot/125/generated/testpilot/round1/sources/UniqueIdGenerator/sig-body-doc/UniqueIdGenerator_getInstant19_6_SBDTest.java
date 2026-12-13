package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBDTest {

    @Test
    public void testGetInstant19() {
        // Verify correct conversion from uniqueId19 to Instant
        long epochMilli = 1622548800123L;                     // a known timestamp
        long uniqueId19 = epochMilli * 1_000_000L;            // encoding used by getUniqueId19()
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant derived from uniqueId19 should match original epoch milli", expected, actual);

        // Verify that a negative uniqueId19 causes IllegalArgumentException
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }
}
