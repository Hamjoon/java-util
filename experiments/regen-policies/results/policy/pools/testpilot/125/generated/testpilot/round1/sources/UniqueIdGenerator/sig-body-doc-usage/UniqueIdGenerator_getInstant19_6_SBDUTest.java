package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBDUTest {

    @Test
    public void testGetInstant19() {
        // ---- Happy path: valid positive ID ----
        long nowMillis = System.currentTimeMillis();
        // The method divides by 1_000_000, so we embed the timestamp in the high‑order digits.
        long uniqueId19 = nowMillis * 1_000_000L + 12345L; // extra low‑order digits are ignored
        Instant expected = Instant.ofEpochMilli(nowMillis);
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        assertEquals("Instant extracted from uniqueId19 should match the original timestamp",
                     expected, actual);

        // ---- Edge case: zero is allowed (represents epoch) ----
        long epochId = 0L; // 0 / 1_000_000 = 0 → epoch milli 0
        Instant epochInstant = UniqueIdGenerator.getInstant19(epochId);
        assertEquals("Zero ID should map to the epoch instant",
                     Instant.ofEpochMilli(0L), epochInstant);

        // ---- Error case: negative ID should throw IllegalArgumentException ----
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertEquals("Invalid uniqueId19: must be positive", e.getMessage());
        }
    }
}
