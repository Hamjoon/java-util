package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemUtilities_hasAvailableMemory_9_SUTest {

    @Test
    public void testHasAvailableMemory() {
        // 0 bytes should always be reported as available
        assertTrue("Zero bytes should always be available", SystemUtilities.hasAvailableMemory(0L));

        // A ridiculously large request should never be satisfied
        assertFalse("Long.MAX_VALUE bytes should never be available", SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));

        // Use the current free memory as a reference point.
        // The free memory reported by the JVM can change, so we capture it once.
        long freeMemory = Runtime.getRuntime().freeMemory();

        // A request that is just one byte less than the current free memory should succeed.
        long justEnough = Math.max(0L, freeMemory - 1L);
        assertTrue("Request just below free memory should be available", SystemUtilities.hasAvailableMemory(justEnough));

        // A request that is one byte more than the current free memory should fail.
        long justTooMuch = freeMemory + 1L;
        assertFalse("Request just above free memory should not be available", SystemUtilities.hasAvailableMemory(justTooMuch));
    }
}
