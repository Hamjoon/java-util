package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 *
 * The current implementation of {@code UniqueIdGenerator.getDate(long)} extracts the
 * timestamp from the *low* 48 bits of the supplied id (the high 16 bits are used for the
 * counter).  The original test encoded the timestamp in the high 48 bits, which caused
 * a mismatch.  This fixed test builds the id according to the actual encoding:
 *
 * <pre>
 *   bits 63..48 : counter (16 bits)
 *   bits 47..0  : timestamp (48 bits, milliseconds since epoch)
 * </pre>
 *
 * The test then verifies that {@code getDate} correctly returns a {@code Date}
 * representing the encoded timestamp.
 */
public class UniqueIdGenerator_getDate_3_STest {

    @Test
    public void testGetDate() {
        // Fixed, known timestamp (milliseconds since epoch)
        long expectedTimestamp = 1622548800000L; // 2021‑06‑01T12:00:00.000Z

        // Use a non‑zero counter to ensure the high bits are not all zero.
        long counter = 0xABCDL; // 16‑bit counter value

        // Build a unique id that matches the internal encoding:
        //   high 16 bits = counter, low 48 bits = timestamp
        long uniqueId = (counter << 48) | (expectedTimestamp & 0xFFFFFFFFFFFFL);

        // Invoke the method under test
        Date actualDate = UniqueIdGenerator.getDate(uniqueId);

        // Verify that a Date object is returned and that its epoch millis match the timestamp we encoded.
        assertNotNull("The returned Date should not be null", actualDate);
        assertEquals("The extracted timestamp should match the encoded timestamp",
                     expectedTimestamp, actualDate.getTime());
    }
}
