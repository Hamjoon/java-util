package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SBUTest {

    @Test
    public void testGetDate() {
        // Fixed timestamp (milliseconds since epoch)
        long timestamp = 1622548800123L; // 2021-06-01T12:00:00.123Z
        // Construct a uniqueId that contains the timestamp in its high-order bits.
        // The lower 5 digits (100_000 divisor) are arbitrary sequence / server id bits.
        long uniqueId = timestamp * 100_000L + 98765L;

        // Expected date derived from the timestamp part only.
        Date expected = new Date(timestamp);
        Date actual = UniqueIdGenerator.getDate(uniqueId);

        // Verify that the date returned matches the timestamp component.
        assertEquals("Date should be derived from the timestamp part of the uniqueId", expected, actual);

        // Additional sanity check: an ID of zero should map to the epoch.
        assertEquals("Zero uniqueId should map to epoch (1970-01-01)", new Date(0L), UniqueIdGenerator.getDate(0L));
    }
}
