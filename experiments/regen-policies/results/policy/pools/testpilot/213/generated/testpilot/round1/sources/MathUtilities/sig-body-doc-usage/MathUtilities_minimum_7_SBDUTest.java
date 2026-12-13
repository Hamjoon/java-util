package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBDUTest {

    @Test
    public void testMinimum() {
        // Test typical case with several values
        BigDecimal[] many = {
                new BigDecimal("5.5"),
                new BigDecimal("2.2"),
                new BigDecimal("9.9")
        };
        BigDecimal resultMany = MathUtilities.minimum(many);
        assertEquals(new BigDecimal("2.2"), resultMany);

        // Test single‑element array – should return the element itself
        BigDecimal single = new BigDecimal("7.7");
        BigDecimal resultSingle = MathUtilities.minimum(single);
        assertEquals(single, resultSingle);

        // Test that a null entry causes IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            // Verify the exception message mentions null BigDecimal
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
