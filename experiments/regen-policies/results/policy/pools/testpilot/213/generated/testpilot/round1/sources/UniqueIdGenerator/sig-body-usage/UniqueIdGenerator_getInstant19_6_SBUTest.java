package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBUTest {

    @Test
    public void testGetInstant19() {
        // ----- Normal operation -------------------------------------------------
        // Choose a known epoch‑millisecond value.
        long epochMilli = 1_622_548_800_123L; // 2021‑06‑01T00:00:00.123Z
        // Build a 19‑digit unique id: timestamp part (epochMilli) * 1_000_000 + some sequence.
        long uniqueId19 = epochMilli * 1_000_000L + 123_456L; // remainder is ignored by the method
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant derived from uniqueId19 should match the epoch milliseconds",
                     expected, actual);

        // ----- Edge case: negative input ----------------------------------------
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the invalid argument.
            assertThat(e.getMessage(), Matchers.containsString("Invalid uniqueId19"));
        }
    }
}
