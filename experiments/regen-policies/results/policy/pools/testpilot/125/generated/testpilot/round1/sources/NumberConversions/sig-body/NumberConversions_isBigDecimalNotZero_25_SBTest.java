package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class NumberConversions_isBigDecimalNotZero_25_SBTest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive non‑zero values should return true
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, mockConverter));
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("-5.123"), mockConverter));

        // Zero values (including different scales) should return false
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.00"), mockConverter));
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("-0.0"), mockConverter));

        // Non‑BigDecimal input should cause a ClassCastException
        try {
            NumberConversions.isBigDecimalNotZero("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException for non‑BigDecimal input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Null input should cause a NullPointerException
        try {
            NumberConversions.isBigDecimalNotZero(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
