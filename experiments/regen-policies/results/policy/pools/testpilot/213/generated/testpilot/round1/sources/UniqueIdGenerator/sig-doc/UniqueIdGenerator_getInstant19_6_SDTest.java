package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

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

        // ----- invalid ID ------------------------------------------------------
        // An ID that was not produced by getUniqueId19() should cause an exception.
        try {
            UniqueIdGenerator.getInstant19(0L); // 0L is not a valid UniqueId19
            fail("Expected IllegalArgumentException for an invalid uniqueId19");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
