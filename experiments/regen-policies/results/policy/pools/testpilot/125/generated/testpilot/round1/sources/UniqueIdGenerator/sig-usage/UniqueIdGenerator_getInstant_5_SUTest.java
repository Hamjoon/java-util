package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 */
public class UniqueIdGenerator_getInstant_5_SUTest {

    @Test
    public void testGetInstant() {
        // ---- Positive case: a freshly generated ID should yield a recent Instant ----
        long id = UniqueIdGenerator.getUniqueId();
        assertTrue("Generated ID should be positive", id > 0L);

        // The method under test
        java.time.Instant instant = UniqueIdGenerator.getInstant(id);
        assertNotNull("Instant extracted from a valid ID must not be null", instant);

        // The timestamp embedded in the ID should be very close to the current system time.
        // Allow a small drift (e.g., 5 seconds) to accommodate execution time.
        long now = System.currentTimeMillis();
        long extracted = instant.toEpochMilli();
        assertThat("Extracted instant should be recent", extracted,
                Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(now - 5_000L),
                        Matchers.lessThanOrEqualTo(now + 5_000L)
                ));

        // ---- Negative case: an obviously malformed ID should cause an exception ----
        long malformedId = -1L; // negative values are not produced by the generator
        try {
            UniqueIdGenerator.getInstant(malformedId);
            fail("Expected IllegalArgumentException for malformed ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – optionally verify the message contains something indicative
            assertThat(expected.getMessage(), Matchers.containsString("Invalid ID"));
        }
    }
}
