package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBDUTest {

    @Test
    public void testMaximum() {
        // Normal case: mixed positive, negative and fractional values
        BigDecimal[] mixed = {
                new BigDecimal("-2.5"),
                new BigDecimal("0"),
                new BigDecimal("1.75"),
                new BigDecimal("3.14159")
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("3.14159"), maxMixed);

        // Single element array should return that element unchanged
        BigDecimal[] single = { new BigDecimal("42.0") };
        BigDecimal maxSingle = MathUtilities.maximum(single);
        assertSame(single[0], maxSingle); // same reference because method returns the element directly

        // Null entry should cause IllegalArgumentException
        BigDecimal[] withNull = {
                new BigDecimal("1"),
                null,
                new BigDecimal("2")
        };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot pass null BigDecimal entry"));
        }
    }
}
