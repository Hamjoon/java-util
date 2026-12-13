package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SystemUtilities_getCurrentProcessId_6_SBTest {

    @Test
    public void testGetCurrentProcessId() {
        // The JVM normally reports its PID as the prefix of RuntimeMXBean.getName().
        // ProcessHandle.current().pid() provides the same PID on Java 9+.
        long expectedPid = ProcessHandle.current().pid();
        long actualPid = SystemUtilities.getCurrentProcessId();

        // Verify that the utility method returns the same PID (or a positive value if unavailable).
        // Using a matcher allows a clear failure message while still handling the unlikely case
        // where the JVM does not expose a PID (in which case both would be 0).
        assertThat("The current process ID should match ProcessHandle.current().pid()", 
                   actualPid, Matchers.is(expectedPid));
    }
}
