package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBDTest {

    @Test
    public void testGetUniqueId19() throws Exception {
        // --------------------------------------------------------------------
        // Reset the static state of UniqueIdGenerator so the test is repeatable.
        // --------------------------------------------------------------------
        Field lastTimeField = UniqueIdGenerator.class.getDeclaredField("lastTimeMillis19");
        lastTimeField.setAccessible(true);
        lastTimeField.setLong(null, 0L);

        Field countField = UniqueIdGenerator.class.getDeclaredField("count2");
        countField.setAccessible(true);
        countField.setInt(null, 0);

        Field lastGeneratedField = UniqueIdGenerator.class.getDeclaredField("lastGeneratedId19");
        lastGeneratedField.setAccessible(true);
        lastGeneratedField.setLong(null, 0L);

        // --------------------------------------------------------------------
        // Obtain the configured serverId (used in the low‑order two digits).
        // --------------------------------------------------------------------
        Field serverIdField = UniqueIdGenerator.class.getDeclaredField("serverId");
        serverIdField.setAccessible(true);
        int expectedServerId = serverIdField.getInt(null);

        // --------------------------------------------------------------------
        // Generate a series of IDs.
        // --------------------------------------------------------------------
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ids.add(UniqueIdGenerator.getUniqueId19());
        }

        // --------------------------------------------------------------------
        // Verify each ID.
        //   * Positive and strictly increasing.
        //   * Low‑order two digits equal the serverId.
        //   * Sequence part (next four digits) stays within 0‑9999.
        //   * Timestamp part (high‑order 13 digits) is close to the current time.
        // --------------------------------------------------------------------
        long previous = -1L;
        for (Long id : ids) {
            assertTrue("ID should be positive", id > 0);
            if (previous != -1L) {
                assertTrue("IDs must be strictly increasing", id > previous);
            }

            // serverId occupies the last two decimal digits
            int actualServerId = (int) (id % 100);
            assertEquals("ServerId part should match the configured value", expectedServerId, actualServerId);

            // sequence occupies the next four decimal digits
            long sequence = (id / 100) % 10_000;
            assertThat("Sequence must be between 0 and 9,999 inclusive",
                    sequence, Matchers.allOf(Matchers.greaterThanOrEqualTo(0L),
                                            Matchers.lessThanOrEqualTo(9_999L)));

            // timestamp occupies the high‑order 13 decimal digits
            long timestamp = id / 1_000_000;
            long now = System.currentTimeMillis();
            // Allow a small drift (a few milliseconds) because the test itself takes time.
            assertThat("Timestamp part should be within a few milliseconds of now",
                    timestamp, Matchers.both(Matchers.greaterThanOrEqualTo(now - 5))
                                      .and(Matchers.lessThanOrEqualTo(now + 5)));

            previous = id;
        }
    }
}
