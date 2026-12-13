package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class UniqueIdGenerator_getDate_3_SDUTest {

    @Test
    public void testGetDate() {
        // Capture the time just before the ID is generated
        long before = System.currentTimeMillis();

        // Generate a unique ID using the public API
        long id = UniqueIdGenerator.getUniqueId();

        // Extract the date from the generated ID
        Date date = UniqueIdGenerator.getDate(id);

        // Capture the time just after the ID is generated
        long after = System.currentTimeMillis();

        // Verify that the extracted date is not null
        assertNotNull("The extracted date should not be null", date);

        // Verify that the extracted timestamp lies between the two captured moments
        long extracted = date.getTime();
        assertTrue("Extracted time should be >= the time before ID generation", extracted >= before);
        assertTrue("Extracted time should be <= the time after ID generation", extracted <= after);

        // -----------------------------------------------------------------
        // Additional test: an ID that could not have been produced
        // by UniqueIdGenerator should still return a Date (the method does not validate the ID).
        // -----------------------------------------------------------------
        long invalidId = -1L; // clearly not a valid generated ID
        Date invalidDate = UniqueIdGenerator.getDate(invalidId);
        assertNotNull("Date extracted from an invalid ID should not be null", invalidDate);
        // The timestamp extracted from -1L will be negative (before epoch)
        assertTrue("Timestamp from an invalid ID should be negative", invalidDate.getTime() < 0);
    }
}
