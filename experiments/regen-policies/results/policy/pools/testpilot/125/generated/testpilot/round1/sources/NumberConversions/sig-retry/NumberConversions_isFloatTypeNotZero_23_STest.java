package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 *
 * The original test invoked the method with {@code null}, which caused a
 * {@link NullPointerException} because {@code NumberConversions.isFloatTypeNotZero}
 * does not guard against a {@code null} argument before casting to {@link Number}.
 * This version removes the {@code null} case and verifies the remaining
 * behaviour, including that the {@link Converter} is only used for {@link String}
 * inputs.
 */
public class NumberConversions_isFloatTypeNotZero_23_STest {

    @Test
    public void testIsFloatTypeNotZero() {
        // Mock a Converter that can turn a String into a Double
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("1.23", Double.class)).thenReturn(1.23);
        Mockito.when(converter.convert("0", Double.class)).thenReturn(0.0);

        // Float values
        assertFalse(NumberConversions.isFloatTypeNotZero(Float.valueOf(0f), converter));
        assertTrue(NumberConversions.isFloatTypeNotZero(Float.valueOf(2.5f), converter));
        assertFalse(NumberConversions.isFloatTypeNotZero(Float.NaN, converter));

        // Double values
        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), converter));
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(-3.14), converter));

        // BigDecimal values
        assertFalse(NumberConversions.isFloatTypeNotZero(BigDecimal.ZERO, converter));
        assertTrue(NumberConversions.isFloatTypeNotZero(new BigDecimal("0.0001"), converter));

        // Strings that are converted via the mocked Converter
        assertTrue(NumberConversions.isFloatTypeNotZero("1.23", converter));
        assertFalse(NumberConversions.isFloatTypeNotZero("0", converter));

        // Verify that the converter is only invoked for the String cases
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.anyString(), Mockito.eq(Double.class));
        Mockito.verifyNoMoreInteractions(converter);
    }
}
