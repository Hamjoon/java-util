package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SDTest {

    @Test
    public void testGetDate() {
        // Capture the time just before the ID is generated
        long before = System.currentTimeMillis();

        // Generate a unique ID using the class under test
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Extract the date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);

        // Capture the time just after the extraction
        long after = System.currentTimeMillis();

        // Verify that a non‑null Date is returned
        assertNotNull("The extracted date should not be null", extractedDate);

        // Verify that the extracted timestamp lies between the two capture points
        long extractedTime = extractedDate.getTime();
        assertTrue("Extracted time should be >= time before ID generation",
                extractedTime >= before);
        assertTrue("Extracted time should be <= time after extraction",
                extractedTime <= after);
    }

    @Test
    public void testGetDateWithInvalidIdReturnsNonNullAndNonNegative() {
        // The implementation does not throw for negative IDs; ensure it returns a sensible value
        Date date = UniqueIdGenerator.getDate(-1L);
        assertNotNull("Date should not be null even for an invalid ID", date);
        // The timestamp extracted from a negative ID should be non‑negative (epoch or later)
        assertTrue("Timestamp should be non‑negative", date.getTime() >= 0);
    }
}
