package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SDTest {

    @Test
    public void testGetDate() {
        // Capture a time window around the ID generation.
        long before = System.currentTimeMillis();
        long uniqueId = UniqueIdGenerator.getUniqueId();
        long after = System.currentTimeMillis();

        // Extract the date from the generated ID.
        Date extracted = UniqueIdGenerator.getDate(uniqueId);
        assertNotNull("The extracted date should not be null", extracted);

        // The extracted timestamp must fall within the window we captured.
        long extractedTime = extracted.getTime();
        assertTrue("Extracted time should be >= the time before ID generation",
                extractedTime >= before);
        assertTrue("Extracted time should be <= the time after ID generation",
                extractedTime <= after);

        // Verify the behaviour for an ID that could not have been produced by getUniqueId().
        // The current implementation does not throw an exception; it simply extracts the
        // timestamp bits. For a clearly invalid ID (e.g., -1L) the resulting date will be
        // far in the future. We assert that this is the case.
        Date illegalDate = UniqueIdGenerator.getDate(-1L);
        assertNotNull("Date for an illegal ID should not be null", illegalDate);
        assertTrue("Date for an illegal ID should be far in the future",
                illegalDate.getTime() > after);
    }
}
