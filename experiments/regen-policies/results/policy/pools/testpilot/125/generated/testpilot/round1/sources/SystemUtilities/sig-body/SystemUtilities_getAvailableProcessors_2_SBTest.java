package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SBTest {

    @Test
    public void testGetAvailableProcessors() {
        // Arrange: compute the expected value using the same logic as the implementation.
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        // Act: invoke the method under test.
        int actual = SystemUtilities.getAvailableProcessors();

        // Assert: the method should return the expected value and be at least 1.
        assertEquals("The number of available processors should match the expected calculation.", expected, actual);
        assertTrue("The number of available processors should be at least 1.", actual >= 1);
    }
}
