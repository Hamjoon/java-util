package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBDTest {

    @Test
    public void testMaximum() {
        // Normal case – verify the maximum of a mixed set of values
        BigDecimal[] normal = {
                new BigDecimal("1.23"),
                new BigDecimal("-5.6"),
                new BigDecimal("10.0"),
                new BigDecimal("3.14")
        };
        BigDecimal result = MathUtilities.maximum(normal);
        assertEquals(new BigDecimal("10.0"), result);

        // Edge case – array containing a null entry should throw IllegalArgumentException
        BigDecimal[] withNull = {
                new BigDecimal("1"),
                null,
                new BigDecimal("2")
        };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null BigDecimal is present");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot pass null"));
        }
    }
}
