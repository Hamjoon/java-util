package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UniqueIdGenerator_getUniqueId_1_SDTest {

    /**
     * Tests that {@link UniqueIdGenerator#getUniqueId()} returns a positive, monotonically increasing
     * value whose encoded components (timestamp, sequence, serverId) conform to the documented format.
     */
    @Test
    public void testGetUniqueId() {
        // Obtain a few IDs
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        // Basic sanity checks
        assertTrue("ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than first (monotonic)", id2 > id1);

        // Decode the components according to the documented format:
        // [timestamp][sequence:3 digits][serverId:2 digits]
        // => serverId = last 2 digits, sequence = next 3 digits, timestamp = the rest.
        long serverId1 = id1 % 100L;
        long sequence1 = (id1 / 100L) % 1000L;
        long timestamp1 = id1 / 100_000L; // 3 (seq) + 2 (server) = 5 digits

        long serverId2 = id2 % 100L;
        long sequence2 = (id2 / 100L) % 1000L;
        long timestamp2 = id2 / 100_000L;

        // Server ID must be within 0‑99
        assertThat("Server ID should be between 0 and 99", serverId1, both(greaterThanOrEqualTo(0L)).and(lessThanOrEqualTo(99L)));
        assertThat("Server ID should be between 0 and 99", serverId2, both(greaterThanOrEqualTo(0L)).and(lessThanOrEqualTo(99L)));

        // Timestamp should be close to the current system time (allow a small drift)
        long now = System.currentTimeMillis();
        assertThat("Timestamp component should be recent", timestamp1, both(greaterThanOrEqualTo(now - 5)).and(lessThanOrEqualTo(now + 5)));
        assertThat("Timestamp component should be recent", timestamp2, both(greaterThanOrEqualTo(now - 5)).and(lessThanOrEqualTo(now + 5)));

        // If both IDs were generated in the same millisecond, the sequence must have incremented by 1.
        // Otherwise, the sequence of the later ID should be reset (typically 0) and the timestamp should be larger.
        if (timestamp1 == timestamp2) {
            assertEquals("Sequence should increment by 1 within the same millisecond", (sequence1 + 1) % 1000, sequence2);
        } else {
            assertTrue("Timestamp should increase when millisecond changes", timestamp2 > timestamp1);
            // When the millisecond changes the sequence usually resets to 0 (implementation‑dependent),
            // but we can at least assert it is within the valid range.
            assertThat("Sequence after millisecond rollover should be within 0‑999", sequence2, both(greaterThanOrEqualTo(0L)).and(lessThanOrEqualTo(999L)));
        }
    }
}
