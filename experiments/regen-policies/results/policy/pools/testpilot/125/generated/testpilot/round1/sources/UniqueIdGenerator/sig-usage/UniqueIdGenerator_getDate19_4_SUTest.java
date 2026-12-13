package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SUTest {

    @Test
    public void testGetDate19() {
        // Generate a fresh 19‑digit unique id
        long uniqueId = UniqueIdGenerator.getUniqueId19();

        // According to the documented format:
        //   timestampMs (13 digits) . sequence (4 digits) . serverId (2 digits)
        // the timestamp component occupies the most‑significant 13 digits.
        // The implementation builds the id as:
        //   id = timestampMs * 1_000_000L + sequence * 100L + serverId
        // therefore the timestamp can be recovered by integer division by 1_000_000L.
        long expectedTimestampMs = uniqueId / 1_000_000L;

        // Expected Date derived from the timestamp
        Date expectedDate = new Date(expectedTimestampMs);

        // Actual Date returned by the method under test
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId);

        // Verify that the epoch milliseconds match exactly.
        assertEquals("The epoch milliseconds extracted from the unique id should match the expected timestamp.",
                     expectedDate.getTime(),
                     actualDate.getTime());

        // Additionally, ensure that the returned Date is a distinct object (not the same reference).
        assertNotSame("The returned Date should be a new instance, not the same object used internally.",
                      expectedDate,
                      actualDate);
    }
}
