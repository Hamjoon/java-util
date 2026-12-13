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
        // Choose a fixed, known timestamp (milliseconds since epoch)
        long expectedTimestamp = 1622548800000L; // 2021‑06‑01T12:00:00.000Z

        // Use a non‑zero counter to ensure the low bits are not all zero.
        long counter = 0xABCDL;

        // Build a unique id that mimics the internal encoding:
        //   high 48 bits = timestamp, low 16 bits = counter
        long uniqueId = (expectedTimestamp << 16) | counter;

        // Invoke the method under test
        Date actualDate = UniqueIdGenerator.getDate(uniqueId);

        // Verify that a Date object is returned and that its epoch millis match the timestamp we encoded.
        assertNotNull("The returned Date should not be null", actualDate);
        assertEquals("The extracted timestamp should match the encoded timestamp",
                     expectedTimestamp, actualDate.getTime());
    }
}
