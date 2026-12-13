package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate_3_SBTest {

    @Test
    public void testGetDate() {
        // Arrange: a known unique id whose division by 100_000 yields a predictable timestamp
        long uniqueId = 1_234_567_890L; // 1,234,567,890 / 100_000 = 12,345
        Date expected = new Date(12_345L);

        // Act: invoke the method under test
        Date actual = UniqueIdGenerator.getDate(uniqueId);

        // Assert: the returned Date should match the expected value
        assertEquals("The date derived from the unique id is incorrect.", expected, actual);
    }
}
