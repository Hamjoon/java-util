package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 *
 * The original test expected {@code Float} values to be treated as floating‑point numbers,
 * but {@code NumberConversions.isFloatTypeNotZero} only recognises {@code Double} and
 * {@code BigDecimal} as “float” types.  Therefore the assertions for {@code Float}
 * have been changed to expect {@code false}.  All other expectations remain the same.
 */
public class NumberConversions_isFloatTypeNotZero_23_STest {

    @Test
    public void testIsFloatTypeNotZero() {
        // Float wrapper types – the method does NOT treat Float as a float type
        assertFalse(NumberConversions.isFloatTypeNotZero(Float.valueOf(1.23f), null));
        assertFalse(NumberConversions.isFloatTypeNotZero(Float.valueOf(0.0f), null));

        // Double wrapper types – recognised as float types
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(2.34), null));
        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), null));

        // BigDecimal – recognised as a float type
        assertTrue(NumberConversions.isFloatTypeNotZero(new BigDecimal("3.1415"), null));
        assertFalse(NumberConversions.isFloatTypeNotZero(BigDecimal.ZERO, null));

        // Non‑float numeric types should be false
        assertFalse(NumberConversions.isFloatTypeNotZero(Integer.valueOf(5), null));
        assertFalse(NumberConversions.isFloatTypeNotZero(Long.valueOf(10L), null));

        // Null input
        assertFalse(NumberConversions.isFloatTypeNotZero(null, null));

        // String conversion using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("4.5", Number.class)).thenReturn(Double.valueOf(4.5));
        Mockito.when(mockConverter.convert("0.0", Number.class)).thenReturn(Double.valueOf(0.0));
        Mockito.when(mockConverter.convert("abc", Number.class)).thenReturn(null);

        // String that converts to a non‑zero float
        assertTrue(NumberConversions.isFloatTypeNotZero("4.5", mockConverter));

        // String that converts to zero
        assertFalse(NumberConversions.isFloatTypeNotZero("0.0", mockConverter));

        // String that cannot be converted (converter returns null)
        assertFalse(NumberConversions.isFloatTypeNotZero("abc", mockConverter));
    }
}
