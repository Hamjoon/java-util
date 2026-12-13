package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_STest {

    @Test
    public void testGetAvailableProcessors() {
        // Obtain the expected value directly from the JDK.
        int expected = Runtime.getRuntime().availableProcessors();

        // Call the method under test.
        int actual = SystemUtilities.getAvailableProcessors();

        // Verify that the method returns the same value as the JDK.
        assertEquals("SystemUtilities.getAvailableProcessors() should match Runtime.availableProcessors()", 
                     expected, actual);
    }
}
