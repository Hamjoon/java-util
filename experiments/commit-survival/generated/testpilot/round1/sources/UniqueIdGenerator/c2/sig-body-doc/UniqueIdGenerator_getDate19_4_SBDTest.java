package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SBDTest {

    @Test
    public void testGetDate19() {
        // Example 1: a non‑zero unique id
        long uniqueId = 1_234_567_890_123L;               // arbitrary value
        Date expected = new Date(uniqueId / 1_000_000L); // should be 1_234_567 ms after epoch
        Date actual = UniqueIdGenerator.getDate19(uniqueId);
        assertEquals("Date derived from uniqueId should match expected value", expected, actual);

        // Example 2: zero unique id should map to epoch start
        long zeroId = 0L;
        Date epoch = new Date(0L);
        assertEquals("Zero uniqueId must return epoch date", epoch, UniqueIdGenerator.getDate19(zeroId));

        // Example 3: verify that the method truncates milliseconds correctly
        long idWithRemainder = 9_999_999L; // 9,999,999 / 1,000,000 = 9 (remainder discarded)
        Date truncated = new Date(9L);
        assertEquals("Method should discard remainder when dividing", truncated, UniqueIdGenerator.getDate19(idWithRemainder));
    }
}
