package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_9_SDUTest {

    @Test
    public void testHasAvailableMemory() {
        // 0 bytes required – should always be true
        assertTrue("Zero bytes should always be reported as available", 
                   SystemUtilities.hasAvailableMemory(0L));

        // Request more than the JVM's maximum memory – should be false
        long maxMemory = Runtime.getRuntime().maxMemory();
        assertFalse("Requesting more than max memory should be reported as unavailable",
                    SystemUtilities.hasAvailableMemory(maxMemory + 1L));

        // Request a modest amount of memory (1 MiB). The expected result depends on the JVM's max memory.
        long oneMiB = 1024L * 1024L;
        boolean hasOneMiB = SystemUtilities.hasAvailableMemory(oneMiB);
        if (maxMemory >= oneMiB) {
            assertTrue("When max memory is at least 1 MiB, the method should report it as available", hasOneMiB);
        } else {
            assertFalse("When max memory is less than 1 MiB, the method should report it as unavailable", hasOneMiB);
        }
    }
}
