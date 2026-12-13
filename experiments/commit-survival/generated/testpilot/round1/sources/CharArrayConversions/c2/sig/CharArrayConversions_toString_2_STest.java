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
    public void testToString() {
        // 1. Char array should be converted to a String containing the same characters.
        char[] chars = new char[]{'x', 'y', 'z'};
        assertEquals("xyz", CharArrayConversions.toString(chars, null));

        // 2. A String should be returned unchanged (or at least equal).
        String original = "testString";
        assertEquals(original, CharArrayConversions.toString(original, null));

        // 3. For a type that is not a char[] or String, the supplied Converter must be used.
        Integer number = 123;
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(number, String.class)).thenReturn("123");

        String converted = CharArrayConversions.toString(number, mockConverter);
        assertEquals("123", converted);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, String.class);
    }
}
