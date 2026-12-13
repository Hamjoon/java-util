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

        // The implementation of getDate divides the ID by 100_000 to obtain the epoch milliseconds.
        Date expected = new Date(uniqueId / 100_000L);
        Date actual   = UniqueIdGenerator.getDate(uniqueId);

        // Verify that the returned Date matches the expected value.
        assertEquals("The date extracted from the unique ID should match the expected value.",
                     expected.getTime(), actual.getTime());
    }
}
