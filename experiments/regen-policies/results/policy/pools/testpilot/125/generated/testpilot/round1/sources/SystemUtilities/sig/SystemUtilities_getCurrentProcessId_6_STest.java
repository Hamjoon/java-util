package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_6_STest {

    @Test
    public void testGetCurrentProcessId() {
        // Retrieve the process ID twice to ensure consistency.
        long firstPid = SystemUtilities.getCurrentProcessId();
        long secondPid = SystemUtilities.getCurrentProcessId();

        // The PID should be a positive number.
        assertThat("Process ID should be greater than zero", firstPid, Matchers.greaterThan(0L));

        // Subsequent calls should return the same PID.
        assertEquals("Subsequent calls should return the same PID", firstPid, secondPid);
    }
}
