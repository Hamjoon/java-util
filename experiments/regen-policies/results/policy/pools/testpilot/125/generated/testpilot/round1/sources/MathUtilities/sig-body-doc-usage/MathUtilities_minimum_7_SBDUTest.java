package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class MathUtilities_minimum_7_SBDUTest {

    @Test
    public void testMinimum() {
        // ----- Typical case with several positive numbers -----
        BigDecimal a = new BigDecimal("10.5");
        BigDecimal b = new BigDecimal("2.3");
        BigDecimal c = new BigDecimal("7.8");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        // compareTo returns 0 when values are numerically equal (ignores scale differences)
        assertEquals(0, result.compareTo(b));

        // ----- Single element array should return the element itself -----
        BigDecimal single = new BigDecimal("123.45");
        assertEquals(0, MathUtilities.minimum(single).compareTo(single));

        // ----- Null entry must cause IllegalArgumentException -----
        try {
            MathUtilities.minimum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ----- Negative numbers: the most negative value is the minimum -----
        BigDecimal minNeg = MathUtilities.minimum(
                new BigDecimal("-5"),
                new BigDecimal("-10"),
                new BigDecimal("0"));
        assertEquals(0, minNeg.compareTo(new BigDecimal("-10")));
    }
}
