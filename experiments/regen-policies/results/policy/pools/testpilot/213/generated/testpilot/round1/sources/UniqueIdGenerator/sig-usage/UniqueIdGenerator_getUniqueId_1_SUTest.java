package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SUTest {

    @Test
    public void testGetUniqueId() {
        // Generate two IDs in quick succession
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        // The IDs must be different and ordered (the generator is monotonic)
        assertNotEquals("Two generated IDs should differ", id1, id2);
        assertTrue("Second ID should be greater than first", id2 > id1);

        // Extract the timestamps embedded in the IDs
        Date date1 = UniqueIdGenerator.getDate(id1);
        Date date2 = UniqueIdGenerator.getDate(id2);

        assertNotNull("Date extracted from first ID must not be null", date1);
        assertNotNull("Date extracted from second ID must not be null", date2);

        // The extracted timestamps should be close to the current system time.
        // Allow a small tolerance to accommodate execution delays.
        long now = System.currentTimeMillis();
        long toleranceMs = 200L; // 200 ms tolerance

        assertTrue(
                "Timestamp of first ID should be within tolerance of now",
                Math.abs(date1.getTime() - now) < toleranceMs
        );
        assertTrue(
                "Timestamp of second ID should be within tolerance of now",
                Math.abs(date2.getTime() - now) < toleranceMs
        );
    }
}
