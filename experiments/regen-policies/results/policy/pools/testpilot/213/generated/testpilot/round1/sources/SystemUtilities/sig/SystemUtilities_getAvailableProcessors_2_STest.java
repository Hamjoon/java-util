package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getAvailableProcessors()}.
 */
public class SystemUtilities_getAvailableProcessors_2_STest {

    @Test
    public void testGetAvailableProcessors() {
        // The value should be at least 1 (a JVM always reports at least one processor)
        int actual = SystemUtilities.getAvailableProcessors();
        assertThat("Processor count should be >= 1", actual, Matchers.greaterThanOrEqualTo(1));

        // It should never exceed the value reported by the runtime
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        assertThat("Processor count should be <= Runtime.availableProcessors()", actual,
                Matchers.lessThanOrEqualTo(runtimeProcessors));

        // Repeated calls should be consistent
        int secondCall = SystemUtilities.getAvailableProcessors();
        assertEquals("Repeated calls should return the same value", actual, secondCall);
    }
}
