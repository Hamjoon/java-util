package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SDTest {

    @Test
    public void testMaximum() {
        // Arrange: create an array of BigDecimal values with a clear maximum
        BigDecimal[] values = {
                new BigDecimal("10.5"),
                new BigDecimal("2.3"),
                new BigDecimal("-5"),
                new BigDecimal("10.5") // duplicate of the maximum to ensure ties are handled
        };

        // Act: invoke the method under test
        BigDecimal max = MathUtilities.maximum(values);

        // Assert: the returned value should be the greatest element in the array
        assertEquals(new BigDecimal("10.5"), max);
    }
}
