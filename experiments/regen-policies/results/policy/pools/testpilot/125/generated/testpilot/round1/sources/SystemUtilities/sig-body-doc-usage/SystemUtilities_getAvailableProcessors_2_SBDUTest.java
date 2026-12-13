package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SBDUTest {

    @Test
    public void testGetAvailableProcessors() {
        // Expected value is the maximum of 1 and the JVM's reported processor count
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        // Call the method under test
        int actual = SystemUtilities.getAvailableProcessors();

        // Verify that the method returns the expected value and is never less than 1
        assertEquals("SystemUtilities.getAvailableProcessors() should return the correct processor count",
                     expected, actual);
        assertTrue("Processor count should be at least 1", actual >= 1);
    }
}
