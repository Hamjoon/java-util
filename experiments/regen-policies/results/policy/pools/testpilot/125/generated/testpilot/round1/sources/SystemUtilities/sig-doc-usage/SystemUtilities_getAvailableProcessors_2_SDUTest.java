package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getAvailableProcessors_2_SDUTest {

    @Test
    public void testGetAvailableProcessors() {
        // Act: obtain the processor count reported by the utility
        int reported = SystemUtilities.getAvailableProcessors();

        // Assert: the value must be a positive integer
        assertTrue("Processor count should be greater than zero", reported > 0);

        // Assert: it should never exceed the JVM's view of the host's processors
        int jvmAvailable = Runtime.getRuntime().availableProcessors();
        assertTrue("Processor count should not exceed Runtime.availableProcessors()", 
                   reported <= jvmAvailable);
    }
}
