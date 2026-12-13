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
 */
public class UniqueIdGenerator_getUniqueId19_2_SDTest {

    @Test
    public void testGetUniqueId19() {
        // Obtain two successive IDs and verify they are strictly increasing.
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID should be greater than the first", second > first);

        // Verify the ID is a positive 19‑digit number.
        String secondStr = Long.toString(second);
        assertEquals("ID should have exactly 19 digits", 19, secondStr.length());
        assertTrue("ID should be positive", second > 0L);

        // Verify the last two digits (the random component) are within 0‑99.
        long randomComponent = second % 100L;
        assertThat("Random component should be between 0 and 99 inclusive",
                randomComponent, Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(0L),
                        Matchers.lessThanOrEqualTo(99L)));

        // Generate a batch of IDs and ensure there are no duplicates.
        Set<Long> ids = new HashSet<>();
        final int batchSize = 1_000;
        for (int i = 0; i < batchSize; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            assertTrue("All generated IDs must be unique", ids.add(id));
        }
        assertEquals("Expected number of unique IDs", batchSize, ids.size());
    }
}
