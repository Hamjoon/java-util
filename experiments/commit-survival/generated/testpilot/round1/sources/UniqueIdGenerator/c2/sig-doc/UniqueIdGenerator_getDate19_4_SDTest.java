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
        // Capture the time just before generating the ID
        long before = System.currentTimeMillis();

        // Generate a 19‑character unique ID
        long uniqueId = UniqueIdGenerator.getUniqueId19();

        // Extract the date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate19(uniqueId);
        assertNotNull("The extracted date should not be null", extractedDate);

        // Capture the time just after generation
        long after = System.currentTimeMillis();

        // Verify that the extracted timestamp falls within the window bounded by before/after
        long extractedTime = extractedDate.getTime();
        assertTrue("Extracted time should be >= the time before generation",
                extractedTime >= before);
        assertTrue("Extracted time should be <= the time after generation",
                extractedTime <= after);
    }
}
