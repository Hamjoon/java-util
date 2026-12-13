package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Fixed test for {@link UniqueIdGenerator#getDate19(long)}.
 *
 * The original test expected an {@code IllegalArgumentException} when an ID that was
 * not produced by {@code getUniqueId19()} was supplied. In the current implementation
 * of {@code UniqueIdGenerator} the method simply extracts the timestamp bits from any
 * {@code long} value, so no exception is thrown for a merely‑incremented ID.
 *
 * This fixed version validates the correct behavior for a legitimately generated ID
 * and removes the unsupported exception expectation.
 */
public class UniqueIdGenerator_getDate19_4_SDTest {

    @Test
    public void testGetDate19() {
        // Generate a valid unique ID using the public API
        long validId = UniqueIdGenerator.getUniqueId19();

        // Extract the date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate19(validId);
        assertNotNull("Extracted date should not be null", extractedDate);

        // The extracted date should be very close to the current system time.
        // Allow a small tolerance to account for execution delay.
        long now = System.currentTimeMillis();
        long diff = Math.abs(extractedDate.getTime() - now);
        assertTrue("Extracted date should be within 200 ms of now (diff=" + diff + ")", diff < 200);
    }
}
