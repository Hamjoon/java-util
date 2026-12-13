package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SDTest {

    @Test
    public void testGetDate() {
        // Generate a unique ID using the public API.
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Extract the date from the generated ID.
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);
        assertNotNull("The extracted date should not be null", extractedDate);

        // The extracted timestamp should be very close to the current system time.
        long now = System.currentTimeMillis();
        long extractedTime = extractedDate.getTime();

        // Allow a small window for execution delay (±200 ms).
        assertThat("Extracted time should be within a reasonable range of now",
                extractedTime,
                Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(now - 200L),
                        Matchers.lessThanOrEqualTo(now + 200L)
                ));
    }
}
