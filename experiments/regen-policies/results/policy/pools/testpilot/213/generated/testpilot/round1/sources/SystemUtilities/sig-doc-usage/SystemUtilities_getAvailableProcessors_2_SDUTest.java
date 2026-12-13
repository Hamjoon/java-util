package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SDUTest {

    @Test
    public void testGetAvailableProcessors() {
        // The method should never return a value less than 1.
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Processor count must be at least 1", processors >= 1);

        // It should never report more processors than the JVM reports.
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        assertTrue("Processor count must not exceed Runtime.availableProcessors()", processors <= runtimeProcessors);

        // Re‑invoking the method should yield the same result (idempotent).
        int processorsAgain = SystemUtilities.getAvailableProcessors();
        assertEquals("Subsequent calls should return the same value", processors, processorsAgain);
    }
}
