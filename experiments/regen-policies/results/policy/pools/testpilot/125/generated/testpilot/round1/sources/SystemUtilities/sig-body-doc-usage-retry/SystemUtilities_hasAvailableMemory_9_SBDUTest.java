package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class SystemUtilities_hasAvailableMemory_9_SBDUTest {

    @Test
    public void testHasAvailableMemory() throws Exception {
        // Obtain the current free memory reported by SystemUtilities via reflection
        // to avoid a direct compile‑time dependency on the (missing) MemoryInfo class.
        Object info = SystemUtilities.getMemoryInfo();
        Method getFreeMemoryMethod = info.getClass().getMethod("getFreeMemory");
        long free = ((Number) getFreeMemoryMethod.invoke(info)).longValue();

        // A request of 0 bytes must always succeed.
        assertTrue("Zero bytes should always be reported as available",
                SystemUtilities.hasAvailableMemory(0L));

        // A request equal to the reported free memory must succeed.
        assertTrue("Exact free memory should be reported as available",
                SystemUtilities.hasAvailableMemory(free));

        // A request slightly less than the reported free memory must succeed.
        if (free > 0) {
            assertTrue("One byte less than free memory should be reported as available",
                    SystemUtilities.hasAvailableMemory(free - 1));
        }

        // A request slightly more than the reported free memory must fail.
        // Guard against overflow – free is never Long.MAX_VALUE in practice.
        if (free < Long.MAX_VALUE) {
            assertFalse("One byte more than free memory should be reported as unavailable",
                    SystemUtilities.hasAvailableMemory(free + 1));
        }

        // An absurdly large request (larger than any realistic free memory) must fail.
        assertFalse("A request for Long.MAX_VALUE bytes should be reported as unavailable",
                SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
