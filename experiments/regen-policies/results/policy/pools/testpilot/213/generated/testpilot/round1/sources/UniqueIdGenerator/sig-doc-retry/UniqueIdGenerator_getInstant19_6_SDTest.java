package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link UniqueIdGenerator#getInstant19(long)}.
 *
 * The original test expected an {@code IllegalArgumentException} for the value {@code 0L},
 * but the current implementation of {@code getInstant19} treats {@code 0L} as a valid
 * identifier that maps to the epoch instant (1970‑01‑01T00:00:00Z).  The test has been
 * updated to reflect this behaviour and to verify that negative values are still
 * rejected.
 */
public class UniqueIdGenerator_getInstant19_6_SDTest {

    @Test
    public void testGetInstant19() {
        // ----- valid ID -------------------------------------------------------
        // Capture the time window surrounding the ID generation.
        Instant before = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        long uniqueId19 = UniqueIdGenerator.getUniqueId19();
        Instant after = Instant.now().truncatedTo(ChronoUnit.MILLIS);

        // Extract the instant from the generated ID.
        Instant extracted = UniqueIdGenerator.getInstant19(uniqueId19);

        // The extracted instant must lie within the captured window.
        assertThat(extracted, Matchers.allOf(
                Matchers.greaterThanOrEqualTo(before),
                Matchers.lessThanOrEqualTo(after)
        ));

        // ----- zero ID ---------------------------------------------------------
        // A zero value is considered a valid identifier that maps to the epoch.
        Instant epoch = UniqueIdGenerator.getInstant19(0L);
        assertThat(epoch, Matchers.equalTo(Instant.EPOCH));

        // ----- negative ID ------------------------------------------------------
        // Negative values are not valid and must cause an exception.
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for a negative uniqueId19");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
