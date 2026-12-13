package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SDTest {

    @Test
    public void testGetAvailableProcessors() {
        // Act: obtain the value from the utility method
        int available = SystemUtilities.getAvailableProcessors();

        // Obtain the baseline from the JVM
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();

        // Assert: the method must always return a positive number
        assertTrue("The number of available processors should be at least 1", available >= 1);

        // Assert: the reported value should never exceed the JVM's view of processors.
        // In Docker or other container environments the utility may return a lower value,
        // but it must never be higher than what the JVM reports.
        assertTrue("The reported processors should not exceed the JVM's available processors",
                available <= runtimeProcessors);
    }
}
