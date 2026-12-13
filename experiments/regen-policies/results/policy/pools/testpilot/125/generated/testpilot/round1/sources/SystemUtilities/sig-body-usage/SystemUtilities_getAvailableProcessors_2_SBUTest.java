package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SBUTest {

    @Test
    public void testGetAvailableProcessors() {
        // Expected value is the maximum of 1 and the JVM's reported processor count.
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        // Actual value from the utility method.
        int actual = SystemUtilities.getAvailableProcessors();

        // Verify that the utility method returns the expected value.
        assertEquals("SystemUtilities.getAvailableProcessors() should return the correct processor count",
                     expected, actual);
    }
}
