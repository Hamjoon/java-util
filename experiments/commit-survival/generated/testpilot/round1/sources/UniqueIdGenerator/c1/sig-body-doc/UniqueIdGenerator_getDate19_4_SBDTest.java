package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SBDTest {

    @Test
    public void testGetDate19() {
        // Arrange: a known uniqueId where the division by 1_000_000 is easy to verify.
        long uniqueId = 1_234_567_890L; // 1_234_567_890 / 1_000_000 = 1234 (integer division)
        Date expectedDate = new Date(1234L); // milliseconds since epoch

        // Act: invoke the method under test.
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId);

        // Assert: the returned Date must match the expected value.
        assertNotNull("The returned Date should not be null", actualDate);
        assertEquals("The time value of the Date is incorrect",
                     expectedDate.getTime(),
                     actualDate.getTime());
    }
}
