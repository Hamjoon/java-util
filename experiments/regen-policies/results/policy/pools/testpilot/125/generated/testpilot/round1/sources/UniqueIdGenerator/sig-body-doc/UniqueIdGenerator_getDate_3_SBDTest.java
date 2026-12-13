package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SBDTest {

    @Test
    public void testGetDate() {
        // Generate a unique ID using the public API.
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // The contract of getDate is to return a Date whose epoch milliseconds
        // equal uniqueId divided by 100_000 (as defined in the source comment).
        Date expected = new Date(uniqueId / 100_000L);
        Date actual = UniqueIdGenerator.getDate(uniqueId);

        // Verify that the returned Date matches the expected value.
        assertEquals("The date extracted from the unique ID is incorrect.", expected, actual);
    }
}
