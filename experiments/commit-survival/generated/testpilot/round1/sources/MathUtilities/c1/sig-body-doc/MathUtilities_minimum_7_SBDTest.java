package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBDTest {

    @Test
    public void testMinimum() {
        // Normal case – mixed positive, negative and zero values
        BigDecimal[] normal = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0")
        };
        BigDecimal result = MathUtilities.minimum(normal);
        assertEquals(new BigDecimal("-2.3"), result);

        // Edge case – array containing a null entry should throw IllegalArgumentException
        BigDecimal[] withNull = {
                new BigDecimal("1.0"),
                null,
                new BigDecimal("3.0")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException due to null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
