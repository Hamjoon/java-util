package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SBTest {

    @Test
    public void testGetDate() {
        // Arrange: a known unique id and the expected Date value.
        long uniqueId = 1_234_567_890L;               // arbitrary positive value
        long expectedMillis = uniqueId / 100_000L;   // the conversion performed by getDate
        Date expectedDate = new Date(expectedMillis);

        // Act: invoke the method under test.
        Date actualDate = UniqueIdGenerator.getDate(uniqueId);

        // Assert: the returned Date has the correct epoch milliseconds.
        assertEquals("The epoch milliseconds should match the conversion logic",
                     expectedDate.getTime(), actualDate.getTime());

        // Assert: the returned Date is a new instance (not the same reference as the expected one).
        assertNotSame("The returned Date should be a new object", expectedDate, actualDate);

        // Additional sanity checks for edge cases.
        // Zero uniqueId should yield epoch start (0 / 100_000 = 0).
        assertEquals(new Date(0L), UniqueIdGenerator.getDate(0L));

        // Negative uniqueId should be handled consistently (division truncates toward zero).
        long negativeId = -123_456L;
        Date negativeDate = UniqueIdGenerator.getDate(negativeId);
        assertEquals(new Date(negativeId / 100_000L), negativeDate);
    }
}
