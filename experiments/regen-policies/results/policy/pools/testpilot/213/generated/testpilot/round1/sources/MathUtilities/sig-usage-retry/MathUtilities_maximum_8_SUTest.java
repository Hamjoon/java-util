package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MathUtilities_maximum_8_SUTest {

    @Test
    public void testMaximumMultipleValues() {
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
    }

    @Test
    public void testMaximumSingleValue() {
        // Verify that the method works with a single element array
        BigDecimal single = new BigDecimal("123.456");
        assertThat(MathUtilities.maximum(single), Matchers.comparesEqualTo(single));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumWithNullEntryThrows() {
        // Verify that passing a null element results in the documented IllegalArgumentException
        BigDecimal[] withNull = new BigDecimal[] { new BigDecimal("5"), null, new BigDecimal("10") };
        MathUtilities.maximum(withNull);
    }
}
