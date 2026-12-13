package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBDUTest {

    @Test
    public void testGetUniqueId19() {
        // Generate two IDs in quick succession
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        // IDs must be positive and monotonically increasing
        assertTrue("First ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than first", id2 > id1);

        // Verify the overall length (19 digits) by converting to a string
        assertEquals("ID should have 19 digits", 19, String.valueOf(id1).length());
        assertEquals("ID should have 19 digits", 19, String.valueOf(id2).length());

        // Decompose the ID according to the documented format:
        // [timestamp:13 digits][sequence:4 digits][serverId:2 digits]
        long timestamp1 = id1 / 1_000_000L;                 // first 13 digits
        long sequence1  = (id1 / 100L) % 10_000L;           // next 4 digits
        long serverId1  = id1 % 100L;                       // last 2 digits

        // Basic range checks
        assertThat("Timestamp part should be non‑negative", timestamp1, Matchers.greaterThanOrEqualTo(0L));
        assertThat("Sequence part should be within 0‑9999", sequence1, Matchers.both(Matchers.greaterThanOrEqualTo(0L)).and(Matchers.lessThanOrEqualTo(9_999L)));
        assertThat("ServerId part should be within 0‑99", serverId1, Matchers.both(Matchers.greaterThanOrEqualTo(0L)).and(Matchers.lessThanOrEqualTo(99L)));

        // Verify that the timestamp can be extracted correctly via the public API
        Date dateFromId = UniqueIdGenerator.getDate19(id1);
        assertNotNull("Date extracted from ID should not be null", dateFromId);
        assertEquals("Timestamp extracted via getDate19 must match the ID's timestamp part",
                     timestamp1, dateFromId.getTime());

        // Ensure that the second ID also respects the same decomposition rules
        long timestamp2 = id2 / 1_000_000L;
        long sequence2  = (id2 / 100L) % 10_000L;
        long serverId2  = id2 % 100L;

        assertThat("Second timestamp part should be >= first timestamp part", timestamp2, Matchers.greaterThanOrEqualTo(timestamp1));
        // If timestamps are equal, the sequence must have increased
        if (timestamp2 == timestamp1) {
            assertTrue("When timestamps are equal, sequence must increase", sequence2 > sequence1);
        }

        // ServerId should be consistent across calls (same JVM instance)
        assertEquals("ServerId should be consistent across IDs", serverId1, serverId2);
    }
}
