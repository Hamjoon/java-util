package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SUTest {

    @Test
    public void testGetDate19() {
        // Capture the time before the ID is generated.
        long before = System.currentTimeMillis();

        // Generate a 19‑digit unique ID.
        long id = UniqueIdGenerator.getUniqueId19();

        // Convert the ID back to a Date.
        Date date = UniqueIdGenerator.getDate19(id);

        // Capture the time after the ID is generated.
        long after = System.currentTimeMillis();

        // The timestamp portion of the ID occupies the high‑order 13 digits.
        // The low‑order 6 digits are: 4‑digit sequence + 2‑digit serverId.
        long timestampFromId = id / 1_000_000L; // strip off the 6 low‑order digits

        // Verify that the Date returned contains exactly the timestamp encoded in the ID.
        assertEquals("The Date's epoch millis should match the timestamp part of the ID",
                     timestampFromId, date.getTime());

        // Additionally, ensure the timestamp lies between the captured bounds.
        assertTrue("The Date should be between the before and after timestamps",
                   date.getTime() >= before && date.getTime() <= after);
    }
}
