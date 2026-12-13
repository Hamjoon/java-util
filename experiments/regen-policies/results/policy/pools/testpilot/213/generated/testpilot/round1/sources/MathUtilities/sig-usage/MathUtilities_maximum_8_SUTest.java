package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MathUtilities_maximum_8_SUTest {

    @Test
    public void testMaximum() {
        // Arrange: create a set of BigDecimal values with different scales and signs
        BigDecimal[] values = new BigDecimal[] {
                new BigDecimal("-10.5"),
                new BigDecimal("0"),
                new BigDecimal("3.14159"),
                new BigDecimal("2.71828"),
                new BigDecimal("3.1416")   // slightly larger than 3.14159
        };

        // Act: invoke the method under test
        BigDecimal result = MathUtilities.maximum(values);

        // Assert: the maximum should be 3.1416
        BigDecimal expected = new BigDecimal("3.1416");
        // Use compareTo to ignore scale differences if any
        assertEquals("Maximum value is not as expected", 0, expected.compareTo(result));

        // Additionally verify that the method works with a single element array
        BigDecimal single = new BigDecimal("123.456");
        assertThat(MathUtilities.maximum(single), Matchers.comparesEqualTo(single));

        // Verify that passing null elements is ignored (if the implementation does so)
        // This part is defensive; if the implementation throws NPE, the test will fail,
        // which is acceptable as it documents the current contract.
        BigDecimal[] withNull = new BigDecimal[] { new BigDecimal("5"), null, new BigDecimal("10") };
        try {
            BigDecimal nullResult = MathUtilities.maximum(withNull);
            // If no exception, the result should be the non‑null maximum
            assertThat(nullResult, Matchers.comparesEqualTo(new BigDecimal("10")));
        } catch (NullPointerException e) {
            // Acceptable if the implementation does not support nulls; just document it.
        }
    }
}
