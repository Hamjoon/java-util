package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SUTest {

    @Test
    public void testGetAvailableProcessors() {
        // The value returned by SystemUtilities should match the JVM's runtime value.
        int expected = Runtime.getRuntime().availableProcessors();

        // First call
        int firstCall = SystemUtilities.getAvailableProcessors();
        assertEquals("First call should match Runtime.availableProcessors()", expected, firstCall);
        assertTrue("Processor count should be positive", firstCall > 0);

        // Second call – should be consistent with the first call and the runtime value.
        int secondCall = SystemUtilities.getAvailableProcessors();
        assertEquals("Second call should be consistent with the first call", firstCall, secondCall);
        assertEquals("Second call should still match Runtime.availableProcessors()", expected, secondCall);
    }
}
