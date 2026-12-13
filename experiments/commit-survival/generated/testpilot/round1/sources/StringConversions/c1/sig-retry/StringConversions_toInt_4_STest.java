package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link StringConversions#toInt(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Integer} directly to {@code toInt}
 * without providing a {@link Converter}.  The implementation of {@code toInt}
 * expects a {@link String} (or a {@code Converter} to handle other types), so
 * passing an {@code Integer} caused a {@code ClassCastException}.  The tests
 * have been rewritten to:
 * <ul>
 *   <li>Validate conversion from numeric strings (including whitespace).</li>
 *   <li>Validate conversion of non‑String objects when a {@code Converter}
 *       is supplied (both an {@code Integer} and a custom type).</li>
 *   <li>Validate that a {@code null} input returns {@code null}.</li>
 * </ul>
 */
public class StringConversions_toInt_4_STest {

    @Test
    public void testToIntFromString() {
        // Conversion from a numeric String
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));

        // Conversion from a String that contains surrounding whitespace
        assertEquals(Integer.valueOf(7), StringConversions.toInt(" 7 ", null));
    }

    @Test
    public void testToIntWithConverterForInteger() {
        // Direct conversion from an Integer instance using a mock Converter
        Integer source = Integer.valueOf(10);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, Integer.class)).thenReturn(source);

        assertEquals(Integer.valueOf(10), StringConversions.toInt(source, mockConverter));
    }

    @Test
    public void testToIntWithConverterForCustomType() {
        // Conversion using a mock Converter for a custom type
        class Custom {}
        Custom custom = new Custom();

        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning an Integer when asked to convert the custom object
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(55);

        assertEquals(Integer.valueOf(55), StringConversions.toInt(custom, mockConverter));
    }

    @Test
    public void testToIntWithNullInput() {
        // Null input should result in a null return value
        assertNull(StringConversions.toInt(null, null));
    }
}
