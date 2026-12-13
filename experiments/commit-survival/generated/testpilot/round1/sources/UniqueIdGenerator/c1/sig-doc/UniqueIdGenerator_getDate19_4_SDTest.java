package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SDTest {

    @Test
    public void testGetDate19() {
        // Capture the time just before the ID is generated
        long before = System.currentTimeMillis();

        // Generate a 19‑character unique ID (the method returns a long)
        long uniqueId = UniqueIdGenerator.getUniqueId19();

        // Extract the date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate19(uniqueId);

        // Capture the time just after the ID was generated
        long after = System.currentTimeMillis();

        // Basic sanity checks
        assertNotNull("The extracted date should not be null", extractedDate);

        long extractedTime = extractedDate.getTime();

        // The timestamp encoded in the ID must fall between the two capture points
        assertTrue(
                "Extracted timestamp should be >= the time before generation and <= the time after generation",
                extractedTime >= before && extractedTime <= after
        );

        // Additionally, the extracted timestamp should be very close to the current time (within 100 ms)
        long now = System.currentTimeMillis();
        assertTrue(
                "Extracted timestamp should be within 100 ms of the current time",
                Math.abs(now - extractedTime) <= 100
        );
    }
}
