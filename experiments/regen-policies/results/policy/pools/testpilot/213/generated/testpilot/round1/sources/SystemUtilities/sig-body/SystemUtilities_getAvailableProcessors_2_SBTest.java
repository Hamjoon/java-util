package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemUtilities_getAvailableProcessors_2_SBTest {

    @Test
    public void testGetAvailableProcessors() {
        // Arrange: compute the expected value using the same logic as the implementation.
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        // Act: invoke the method under test.
        int actual = SystemUtilities.getAvailableProcessors();

        // Assert: the method should return the expected value and be at least 1.
        assertEquals("The returned processor count should match the expected calculation.", expected, actual);
        assertThat("Processor count should be >= 1", actual, Matchers.greaterThanOrEqualTo(1));
    }
}
