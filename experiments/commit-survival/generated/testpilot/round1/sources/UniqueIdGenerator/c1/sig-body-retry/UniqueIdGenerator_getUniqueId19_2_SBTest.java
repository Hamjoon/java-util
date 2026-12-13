package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 * The test verifies that the method returns a positive 19‑digit value
 * and that successive calls produce unique values (no collisions).
 *
 * NOTE: The upper bound of a {@code long} is {@code Long.MAX_VALUE}
 * (9 223 372 036 854 775 807), which is the largest 19‑digit number that can be
 * represented.  The original test used the literal {@code 10_000_000_000_000_000_000L}
 * (10¹⁹) which exceeds this limit and caused a compilation error.
 * The test has been corrected to use {@code Long.MAX_VALUE} as the upper bound.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBTest {

    @Test
    public void testGetUniqueId19() {
        final int CALL_COUNT = 1000;
        Set<Long> ids = new HashSet<>(CALL_COUNT);

        for (int i = 0; i < CALL_COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // Verify the id is positive
            assertTrue("ID should be positive", id > 0L);

            // Verify the id has 19 digits (i.e., >= 10^18 and <= Long.MAX_VALUE)
            assertThat("ID should be a 19‑digit number",
                    id, Matchers.allOf(
                            Matchers.greaterThanOrEqualTo(1_000_000_000_000_000_000L),
                            Matchers.lessThanOrEqualTo(Long.MAX_VALUE)));

            // Verify uniqueness
            assertTrue("Duplicate ID detected: " + id, ids.add(id));
        }

        // Final sanity check: we should have exactly CALL_COUNT unique IDs
        assertEquals("Unexpected number of unique IDs", CALL_COUNT, ids.size());
    }
}
