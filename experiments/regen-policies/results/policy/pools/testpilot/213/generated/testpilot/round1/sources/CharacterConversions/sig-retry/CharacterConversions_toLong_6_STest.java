package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toLong(Object, Converter)}.
 */
public class CharacterConversions_toLong_6_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion from a Character – should return the Unicode code point.
        Character ch = 'A'; // Unicode 65
        long fromChar = CharacterConversions.toLong(ch, null);
        assertEquals(65L, fromChar);

        // 2. Direct conversion from a Number (Integer) – should return its long value.
        Integer intValue = 42;
        long fromInteger = CharacterConversions.toLong(intValue, null);
        assertEquals(42L, fromInteger);

        // 3. Conversion of a numeric String via a supplied Converter.
        //    CharacterConversions does not handle String directly, so we rely on the fallback Converter.
        String numericString = "123456789";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(numericString, Long.class)).thenReturn(123456789L);
        long fromString = CharacterConversions.toLong(numericString, stringConverter);
        assertEquals(123456789L, fromString);

        // 4. Fallback to the supplied Converter when the type is not directly supported.
        //    We create a mock Converter that returns a predetermined value for a custom object.
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Long.class)).thenReturn(999L);
        long fromCustom = CharacterConversions.toLong(customObj, mockConverter);
        assertEquals(999L, fromCustom);

        // 5. Null input should be treated as zero (the typical contract of the library).
        long fromNull = CharacterConversions.toLong(null, null);
        assertEquals(0L, fromNull);
    }
}
