package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getAvailableProcessors()}.
 */
public class SystemUtilities_getAvailableProcessors_2_SDTest {

    @Test
    public void testGetAvailableProcessors() {
        // Act
        int available = SystemUtilities.getAvailableProcessors();

        // Assert that the method never returns a non‑positive value.
        assertThat("Available processors should be at least 1", available, Matchers.greaterThanOrEqualTo(1));

        // The value should never exceed the number reported by the JVM itself.
        int jvmProcessors = Runtime.getRuntime().availableProcessors();
        assertThat("Available processors should not exceed JVM's available processors",
                available, Matchers.lessThanOrEqualTo(jvmProcessors));
    }
}
