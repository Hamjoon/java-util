package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * SDU (Simple Direct Unit) test for {@link UniqueIdGenerator#getUniqueId19()}.
 * <p>
 * The test verifies:
 * <ul>
 *   <li>Returned IDs are positive.</li>
 *   <li>Each subsequent ID is greater than the previous one (monotonic).</li>
 *   <li>All generated IDs are unique.</li>
 *   <li>The embedded timestamp (via {@link UniqueIdGenerator#getDate19(long)}) is plausible:
 *       it is not in the future and is within a few seconds of the current system time.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId19_2_SDUTest {

    @Test
    public void testGetUniqueId19() {
        final int iterations = 1000;               // enough to exercise the sequence logic
        long previousId = -1L;
        Set<Long> seen = new HashSet<>(iterations);

        for (int i = 0; i < iterations; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // 1. ID must be positive
            assertTrue("Generated ID should be positive", id > 0);

            // 2. IDs must be strictly increasing
            assertTrue("Generated ID should be greater than the previous one", id > previousId);
            previousId = id;

            // 3. IDs must be unique
            assertTrue("Generated ID should be unique", seen.add(id));

            // 4. Extract timestamp and verify it is reasonable
            Date timestamp = UniqueIdGenerator.getDate19(id);
            assertNotNull("Timestamp extracted from ID must not be null", timestamp);

            long now = System.currentTimeMillis();

            // Timestamp must not be in the future
            assertThat("Timestamp should not be after the current time",
                    timestamp.getTime(), Matchers.lessThanOrEqualTo(now));

            // Timestamp should be recent (within the last 5 seconds)
            assertThat("Timestamp should be recent (within 5 seconds)",
                    timestamp.getTime(), Matchers.greaterThanOrEqualTo(now - 5_000));
        }

        // Final sanity check: we really saw the expected number of distinct IDs
        assertEquals("All generated IDs should be distinct", iterations, seen.size());
    }
}
