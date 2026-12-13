package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getDate_3_SBDTest {

    @Test
    public void testGetDate() {
        // Arrange: choose a deterministic uniqueId value
        long uniqueId = 123_456_789L; // arbitrary positive number

        // The implementation divides the id by 100_000 to obtain the epoch milliseconds
        Date expected = new Date(uniqueId / 100_000L);

        // Act: invoke the method under test
        Date actual = UniqueIdGenerator.getDate(uniqueId);

        // Assert: the returned Date must match the expected value exactly
        assertEquals("The Date returned by getDate should be uniqueId / 100_000 milliseconds since epoch",
                     expected, actual);
    }
}
