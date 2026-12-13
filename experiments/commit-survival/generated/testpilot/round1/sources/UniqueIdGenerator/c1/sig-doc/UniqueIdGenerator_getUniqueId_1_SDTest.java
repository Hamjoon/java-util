package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * The test verifies that the generated IDs are strictly increasing,
 * that the machine‑identifier portion (last two digits) stays constant,
 * and that the per‑millisecond counter portion stays within the documented 0‑999 range.
 */
public class UniqueIdGenerator_getUniqueId_1_SDTest {

    @Test
    public void testGetUniqueId() {
        // Obtain two successive IDs
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        // 1. IDs must be strictly increasing
        assertTrue("Second ID should be greater than the first", id2 > id1);

        // 2. The last two digits represent the machine identifier and must be identical
        long machineId1 = id1 % 100L;
        long machineId2 = id2 % 100L;
        assertEquals("Machine identifier should be constant across calls", machineId1, machineId2);

        // 3. Extract the three‑digit per‑millisecond counter (the digits just before the machine id)
        int counter1 = (int) ((id1 / 100L) % 1000L);
        int counter2 = (int) ((id2 / 100L) % 1000L);

        // Counter must be within 0‑999 inclusive
        assertThat("Counter of first ID out of range", counter1,
                Matchers.allOf(Matchers.greaterThanOrEqualTo(0), Matchers.lessThanOrEqualTo(999)));
        assertThat("Counter of second ID out of range", counter2,
                Matchers.allOf(Matchers.greaterThanOrEqualTo(0), Matchers.lessThanOrEqualTo(999)));

        // 4. The time component (everything except the last 5 digits) must be non‑decreasing
        long timePart1 = id1 / 100_000L; // remove counter (3) + machine id (2) digits
        long timePart2 = id2 / 100_000L;
        assertTrue("Time component should not go backwards", timePart2 >= timePart1);
    }
}
