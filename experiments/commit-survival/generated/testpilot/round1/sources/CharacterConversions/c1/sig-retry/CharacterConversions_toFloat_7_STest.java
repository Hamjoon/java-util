package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // 1. Direct conversion from a Character – should use the Unicode code point.
        assertEquals(65.0f, CharacterConversions.toFloat('A', null), 0.00001f);

        // 2. Conversion from a numeric String via a supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "12.34";
        Mockito.when(mockConverter.convert(numericString, Float.class)).thenReturn(12.34f);
        float stringResult = CharacterConversions.toFloat(numericString, mockConverter);
        assertEquals(12.34f, stringResult, 0.00001f);
        Mockito.verify(mockConverter).convert(numericString, Float.class);

        // 3. Conversion from a Number (Integer).
        assertEquals(7.0f, CharacterConversions.toFloat(Integer.valueOf(7), null), 0.00001f);

        // 4. Fallback to the supplied Converter for an unsupported type.
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Float.class)).thenReturn(3.14f);
        float unknownResult = CharacterConversions.toFloat(unknown, mockConverter);
        assertEquals(3.14f, unknownResult, 0.00001f);
        Mockito.verify(mockConverter).convert(unknown, Float.class);
    }
}
