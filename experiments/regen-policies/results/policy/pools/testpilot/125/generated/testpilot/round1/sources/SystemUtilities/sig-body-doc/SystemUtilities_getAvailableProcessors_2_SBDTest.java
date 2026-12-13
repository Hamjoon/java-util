package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SystemUtilities_getAvailableProcessors_2_SBDTest {

    @Test
    public void testGetAvailableProcessors() {
        // Arrange: obtain the raw processor count from the JVM
        int rawProcessorCount = Runtime.getRuntime().availableProcessors();

        // Act: call the utility method under test
        int availableProcessors = SystemUtilities.getAvailableProcessors();

        // Assert: the utility should never return less than 1
        assertThat(availableProcessors, Matchers.greaterThanOrEqualTo(1));

        // Assert: the value should be the max of 1 and the raw count
        assertEquals(Math.max(1, rawProcessorCount), availableProcessors);
    }
}
