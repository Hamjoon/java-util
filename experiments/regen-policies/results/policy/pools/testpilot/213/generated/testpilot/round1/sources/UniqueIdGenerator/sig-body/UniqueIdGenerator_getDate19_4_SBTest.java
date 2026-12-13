package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SBTest {

    @Test
    public void testGetDate19() {
        // A known micro‑second based unique id (19‑digit style)
        // 1_600_000_000_000_000_000L  ->  milliseconds = 1_600_000_000_000L
        long uniqueId19 = 1_600_000_000_000_000_000L;
        Date expected = new Date(uniqueId19 / 1_000_000L); // 1_600_000_000_000 ms since epoch
        Date actual = UniqueIdGenerator.getDate19(uniqueId19);

        // Verify that the returned Date has the exact same epoch millisecond value
        assertEquals("The Date returned by getDate19 should match the expected epoch milliseconds",
                     expected.getTime(),
                     actual.getTime());

        // Additional sanity check: a zero value should map to the epoch start (1970‑01‑01)
        Date epoch = UniqueIdGenerator.getDate19(0L);
        assertEquals("Zero uniqueId19 should produce the epoch start date",
                     0L,
                     epoch.getTime());
    }
}
