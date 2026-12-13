package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGenerator_getDate_3_SDTest {

    @Test
    public void testGetDate() {
        // Capture the time just before the ID is generated
        long before = System.currentTimeMillis();

        // Generate a unique ID using the library under test
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Extract the date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);

        // Capture the time immediately after the ID generation
        long after = System.currentTimeMillis();

        // Basic sanity checks
        assertNotNull("The extracted date should not be null", extractedDate);

        long extractedTime = extractedDate.getTime();

        // The timestamp encoded in the ID should fall between the two captured moments
        assertTrue(
                "Extracted time should be >= the time before ID generation",
                extractedTime >= before
        );
        assertTrue(
                "Extracted time should be <= the time after ID generation",
                extractedTime <= after
        );
    }
}
