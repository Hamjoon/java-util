package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SBDUTest {

    @Test
    public void testGetAvailableProcessors() {
        // Expected value is the runtime's available processors, but never less than 1
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        // First call
        int firstCall = SystemUtilities.getAvailableProcessors();
        assertEquals("First call should return the correct processor count", expected, firstCall);

        // Second call – should be consistent
        int secondCall = SystemUtilities.getAvailableProcessors();
        assertEquals("Second call should return the same processor count as the first call", firstCall, secondCall);
    }
}
