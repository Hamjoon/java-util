package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_STest {

    @Test
    public void testToString_withCharArray() {
        // 1. Char array should be converted to a String containing the same characters.
        char[] chars = new char[]{'x', 'y', 'z'};
        assertEquals("xyz", CharArrayConversions.toString(chars, null));
    }

    @Test
    public void testToString_withString_usingConverter() {
        // 2. When a String is supplied, the method falls back to the Converter.
        //    The real implementation casts to char[] without checking, so we must provide a Converter.
        String original = "testString";

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(original, String.class)).thenReturn(original);

        String result = CharArrayConversions.toString(original, mockConverter);
        assertEquals(original, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(original, String.class);
    }

    @Test
    public void testToString_withOtherType_usingConverter() {
        // 3. For a type that is not a char[] or String, the supplied Converter must be used.
        Integer number = 123;
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(number, String.class)).thenReturn("123");

        String converted = CharArrayConversions.toString(number, mockConverter);
        assertEquals("123", converted);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, String.class);
    }
}
