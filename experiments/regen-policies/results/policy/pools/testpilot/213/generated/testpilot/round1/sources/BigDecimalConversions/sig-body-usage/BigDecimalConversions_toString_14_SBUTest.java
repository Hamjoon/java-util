package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_14_SBUTest {

    @Test
    public void testToString() {
        // Create a mock Converter – the method under test should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal BigDecimal with trailing zeros after the decimal point.
        BigDecimal bd1 = new BigDecimal("123.4500");
        String s1 = BigDecimalConversions.toString(bd1, mockConverter);
        assertEquals("123.45", s1);

        // 2. Zero value with many trailing zeros.
        BigDecimal bdZero = new BigDecimal("0.0000");
        String sZero = BigDecimalConversions.toString(bdZero, mockConverter);
        assertEquals("0", sZero);

        // 3. Whole number (no decimal part) – should stay unchanged.
        BigDecimal bdWhole = new BigDecimal("1000");
        String sWhole = BigDecimalConversions.toString(bdWhole, mockConverter);
        assertEquals("1000", sWhole);

        // Verify that the mock Converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);

        // 4. Passing a non‑BigDecimal should result in a ClassCastException.
        try {
            BigDecimalConversions.toString("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do.
        }
    }
}
