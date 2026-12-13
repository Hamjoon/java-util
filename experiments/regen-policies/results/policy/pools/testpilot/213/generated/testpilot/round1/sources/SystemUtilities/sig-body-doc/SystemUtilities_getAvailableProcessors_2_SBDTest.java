package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SBDTest {

    @Test
    public void testGetAvailableProcessors() {
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());
        int actual = SystemUtilities.getAvailableProcessors();
        assertEquals("SystemUtilities.getAvailableProcessors() should return the max of 1 and Runtime.availableProcessors()", expected, actual);
    }
}
