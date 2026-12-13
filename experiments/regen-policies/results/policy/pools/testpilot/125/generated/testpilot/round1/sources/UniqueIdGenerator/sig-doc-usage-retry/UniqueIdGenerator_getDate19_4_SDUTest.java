package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SDUTest {

    @Test
    public void testGetDate19() {
        // --- happy path -------------------------------------------------------
        // Generate a valid 19‑digit ID
        long id = UniqueIdGenerator.getUniqueId19();

        // The timestamp occupies the most‑significant 13 digits.
        // Remove the lower 6 digits (sequence + serverId) to obtain the ms value.
        long expectedMillis = id / 1_000_000L;
        Date expectedDate = new Date(expectedMillis);

        // Extract the date via the method under test
        Date actualDate = UniqueIdGenerator.getDate19(id);

        // The two Date objects should be equal (millisecond precision)
        assertEquals("The extracted date does not match the timestamp embedded in the ID",
                     expectedDate, actualDate);

        // --- non‑generated ID handling ----------------------------------------
        // An ID that was not produced by getUniqueId19() should still be processed
        // (the method does not validate the source of the ID). We verify that the
        // returned date corresponds to the same division logic used internally.
        long invalidId = 12345L; // far too short to be a valid 19‑digit ID
        long expectedInvalidMillis = invalidId / 1_000_000L;
        Date expectedInvalidDate = new Date(expectedInvalidMillis);

        Date actualInvalidDate = UniqueIdGenerator.getDate19(invalidId);

        assertEquals("Date derived from an arbitrary ID does not match the expected calculation",
                     expectedInvalidDate, actualInvalidDate);
    }
}
