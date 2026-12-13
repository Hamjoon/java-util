package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SBDUTest {

    /**
     * Verifies that {@link UniqueIdGenerator#getUniqueId()} returns a
     * positive, monotonically‑increasing value and that the encoded timestamp
     * component never goes backwards.
     *
     * The ID layout (as described in the source) is:
     *   [timestampMs (13‑14 digits)][sequence (3 digits)][serverId (2 digits)]
     *   → long value = timestamp * 100_000 + sequence * 100 + serverId
     *
     * This test extracts the timestamp part (by dividing by 100_000) and
     * checks that it never decreases while generating a batch of IDs.
     */
    @Test
    public void testGetUniqueId() {
        final int BATCH = 500;               // enough to cross a millisecond boundary on most machines
        long previousId = -1L;
        long previousTimestamp = -1L;

        for (int i = 0; i < BATCH; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // 1. ID must be positive
            assertTrue("Generated ID should be positive", id > 0);

            // 2. IDs must be strictly increasing
            if (previousId != -1L) {
                assertTrue("IDs must be monotonically increasing", id > previousId);
            }

            // 3. Extract timestamp component and ensure it never goes backwards
            long timestamp = id / 100_000L;   // integer division drops sequence & serverId
            if (previousTimestamp != -1L) {
                assertTrue("Timestamp component must not decrease", timestamp >= previousTimestamp);
            }

            // 4. (Optional sanity) serverId component must be in the range 0‑99
            long serverId = id % 100L;
            assertTrue("ServerId component should be between 0 and 99 inclusive", serverId >= 0 && serverId <= 99);

            // 5. (Optional sanity) sequence component must be in the range 0‑999
            long sequence = (id / 100L) % 1000L;
            assertTrue("Sequence component should be between 0 and 999 inclusive", sequence >= 0 && sequence <= 999);

            // remember for next iteration
            previousId = id;
            previousTimestamp = timestamp;
        }
    }
}
