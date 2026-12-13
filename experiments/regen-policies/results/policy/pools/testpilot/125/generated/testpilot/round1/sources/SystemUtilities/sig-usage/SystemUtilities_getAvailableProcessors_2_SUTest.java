package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SystemUtilities_getAvailableProcessors_2_SUTest {

    @Test
    public void testGetAvailableProcessors() {
        // The expected value is what the JDK reports.
        int expected = Runtime.getRuntime().availableProcessors();

        // Call the method under test.
        int actual = SystemUtilities.getAvailableProcessors();

        // Verify that the method returns a sensible (positive) number.
        assertThat("Available processors should be greater than zero", actual, Matchers.greaterThan(0));

        // Verify that the method mirrors the JDK's value.
        assertEquals("SystemUtilities.getAvailableProcessors() should match Runtime.availableProcessors()", expected, actual);
    }
}
