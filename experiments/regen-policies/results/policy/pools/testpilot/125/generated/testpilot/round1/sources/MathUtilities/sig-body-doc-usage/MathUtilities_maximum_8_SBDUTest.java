package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBDUTest {

    @Test
    public void testMaximum() {
        // Normal case: multiple values
        BigDecimal[] many = {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("2.8")
        };
        BigDecimal maxMany = MathUtilities.maximum(many);
        assertEquals(new BigDecimal("3.2"), maxMany);

        // Single element case – should return the same instance
        BigDecimal single = new BigDecimal("5.0");
        BigDecimal maxSingle = MathUtilities.maximum(single);
        assertSame(single, maxSingle);

        // Null entry should cause IllegalArgumentException
        try {
            MathUtilities.maximum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
