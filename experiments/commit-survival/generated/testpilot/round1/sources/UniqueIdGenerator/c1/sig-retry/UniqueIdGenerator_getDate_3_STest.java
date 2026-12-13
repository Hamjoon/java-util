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
        // Known timestamp (e.g., 2021‑06‑01 00:00:00 UTC)
        long knownMillis = 1622505600000L; // 2021-06-01T00:00:00Z

        // UniqueIdGenerator builds IDs as (timestamp << 16) | counter (counter is 16‑bit)
        // Use an arbitrary counter value to ensure it does not affect the date extraction.
        long counter = 0xABCDL;
        long uniqueId = (knownMillis << 16) | counter;

        // Invoke the method under test
        Date extractedDate = UniqueIdGenerator.getDate(uniqueId);

        // Verify that the extracted date matches the timestamp encoded in the ID.
        // The implementation extracts the timestamp by shifting the ID right 16 bits,
        // so we compute the expected value using the same operation.
        long expectedMillis = uniqueId >>> 16;

        assertNotNull("The extracted Date should not be null", extractedDate);
        assertEquals("The extracted Date should represent the timestamp encoded in the ID",
                     expectedMillis, extractedDate.getTime());
    }
}
