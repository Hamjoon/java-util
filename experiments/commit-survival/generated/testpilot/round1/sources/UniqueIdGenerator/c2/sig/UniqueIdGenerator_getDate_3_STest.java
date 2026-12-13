package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_STest {

    @Test
    public void testGetDate() {
        // Capture the time before generating the unique id
        long before = System.currentTimeMillis();

        // Generate a unique id using the class under test
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Extract the date from the generated id
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);
        assertNotNull("The extracted date should not be null", extractedDate);

        // Capture the time after generation
        long after = System.currentTimeMillis();

        // The timestamp encoded in the id should lie between the two captured moments
        long extractedTime = extractedDate.getTime();
        assertTrue("Extracted time should be >= time before generation",
                extractedTime >= before);
        assertTrue("Extracted time should be <= time after generation",
                extractedTime <= after);
    }
}
