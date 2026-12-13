package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SUTest {

    @Test
    public void testGetDate() {
        // Capture the time just before the ID is generated.
        long before = System.currentTimeMillis();

        // Generate a unique ID using the class under test.
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Retrieve the Date embedded in the unique ID.
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);
        assertNotNull("The extracted Date should not be null", extractedDate);

        // Capture the time just after the ID is generated.
        long after = System.currentTimeMillis();

        // The timestamp encoded in the ID should fall between the two captured moments.
        long extractedTime = extractedDate.getTime();
        assertTrue(
                "Extracted timestamp should be >= the time before ID generation",
                extractedTime >= before);
        assertTrue(
                "Extracted timestamp should be <= the time after ID generation",
                extractedTime <= after);
    }
}
