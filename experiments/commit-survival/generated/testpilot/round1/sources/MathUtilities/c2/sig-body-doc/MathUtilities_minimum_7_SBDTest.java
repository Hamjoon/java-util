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
        // Normal case: multiple values, expect the smallest one.
        BigDecimal[] many = {
                new BigDecimal("10.5"),
                new BigDecimal("2.3"),
                new BigDecimal("7.8")
        };
        BigDecimal resultMany = MathUtilities.minimum(many);
        assertEquals(new BigDecimal("2.3"), resultMany);

        // Single element case: should return the element itself.
        BigDecimal single = new BigDecimal("5.0");
        BigDecimal resultSingle = MathUtilities.minimum(single);
        assertEquals(single, resultSingle);

        // Null entry case: should throw IllegalArgumentException.
        try {
            MathUtilities.minimum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
