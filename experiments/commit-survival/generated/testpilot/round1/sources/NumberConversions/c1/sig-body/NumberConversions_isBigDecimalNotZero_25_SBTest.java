package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class NumberConversions_isBigDecimalNotZero_25_SBTest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal positive = new BigDecimal("123.456");
        BigDecimal negative = new BigDecimal("-0.001");

        // Act & Assert
        // Zero should return false
        assertFalse(NumberConversions.isBigDecimalNotZero(zero, converter));

        // Non‑zero values should return true
        assertTrue(NumberConversions.isBigDecimalNotZero(positive, converter));
        assertTrue(NumberConversions.isBigDecimalNotZero(negative, converter));

        // Passing a non‑BigDecimal should result in a ClassCastException
        try {
            NumberConversions.isBigDecimalNotZero("not a BigDecimal", converter);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException expected) {
            // Expected exception
        }
    }
}
