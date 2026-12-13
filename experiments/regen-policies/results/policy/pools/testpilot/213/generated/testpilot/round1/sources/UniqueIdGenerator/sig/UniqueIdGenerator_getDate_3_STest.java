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
        // Generate a unique id using the library under test.
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // Convert the id back to a Date.
        Date extracted = UniqueIdGenerator.getDate(uniqueId);

        // The method must never return null.
        assertNotNull("The extracted date should not be null", extracted);

        // The extracted timestamp should be very close to the current system time.
        long now = System.currentTimeMillis();
        long diff = Math.abs(extracted.getTime() - now);

        // Allow a small window for execution delay (e.g., 200 ms).
        assertTrue("The extracted date should be within 200 ms of now, but was " + diff + " ms away",
                diff < 200);
    }
}
