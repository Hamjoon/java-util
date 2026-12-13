package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate_3_SBTest {

    @Test
    public void testGetDate() {
        // Arrange: a known uniqueId value
        long uniqueId = 1_234_567_890L; // arbitrary positive number

        // Act: invoke the method under test
        Date result = UniqueIdGenerator.getDate(uniqueId);

        // Assert: the date should be constructed from uniqueId / 100_000
        long expectedMillis = uniqueId / 100_000L; // integer division as in the implementation
        Date expected = new Date(expectedMillis);

        // The resulting Date must equal the expected Date
        assertEquals("Date milliseconds should match expected calculation", expected.getTime(), result.getTime());

        // The returned Date should be a new instance, not the same reference as the expected one
        assertNotSame("Resulting Date should be a new instance", expected, result);
    }
}
