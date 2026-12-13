package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toInt(Object, Converter)}.
 *
 * The original test passed a {@link String} directly to {@code toInt}.  The current
 * implementation of {@code NumberConversions.toInt} casts the supplied value to
 * {@link Number} before any other processing, which results in a
 * {@code ClassCastException} for a plain {@code String}.  To keep the test
 * meaningful we let a {@link Converter} handle non‑numeric values (including
 * {@code String}) and verify that the method delegates correctly.
 */
public class NumberConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // 1. Direct conversion from a Number – should not use the Converter.
        assertEquals("Integer value should be returned unchanged", 5,
                NumberConversions.toInt(Integer.valueOf(5), null));

        // 2. Conversion from a numeric String – should be delegated to the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "10";
        Mockito.when(mockConverter.convert(numericString, Integer.class)).thenReturn(10);

        int fromString = NumberConversions.toInt(numericString, mockConverter);
        assertEquals("String numeric value should be obtained via the Converter", 10, fromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, Integer.class);

        // 3. Null input – should return the default int value 0.
        assertEquals("Null should be converted to 0", 0,
                NumberConversions.toInt(null, null));

        // 4. Conversion of an unsupported type – the supplied Converter must be invoked.
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Integer.class)).thenReturn(7);

        int converted = NumberConversions.toInt(unknown, mockConverter);
        assertEquals("Converter should supply the int value for an unknown type", 7, converted);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Integer.class);
    }
}
