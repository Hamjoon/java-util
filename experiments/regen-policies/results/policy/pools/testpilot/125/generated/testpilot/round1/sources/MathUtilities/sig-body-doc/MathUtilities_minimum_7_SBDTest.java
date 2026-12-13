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
        // Normal case: array with several values
        BigDecimal[] many = {
                new BigDecimal("10.5"),
                new BigDecimal("2.3"),
                new BigDecimal("7.8")
        };
        BigDecimal minMany = MathUtilities.minimum(many);
        assertEquals(new BigDecimal("2.3"), minMany);

        // Single‑element array should return that element unchanged
        BigDecimal[] single = { new BigDecimal("-5") };
        assertEquals(new BigDecimal("-5"), MathUtilities.minimum(single));

        // Null entry must cause IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("1"), null };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException when a null BigDecimal is present");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
