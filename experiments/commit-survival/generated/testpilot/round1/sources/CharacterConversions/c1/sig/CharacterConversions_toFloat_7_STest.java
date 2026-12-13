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

        // 2. Conversion from a numeric String.
        assertEquals(12.34f, CharacterConversions.toFloat("12.34", null), 0.00001f);

        // 3. Conversion from a Number (Integer).
        assertEquals(7.0f, CharacterConversions.toFloat(Integer.valueOf(7), null), 0.00001f);

        // 4. Fallback to the supplied Converter for an unsupported type.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Float.class)).thenReturn(3.14f);

        float result = CharacterConversions.toFloat(unknown, mockConverter);
        assertEquals(3.14f, result, 0.00001f);
        Mockito.verify(mockConverter).convert(unknown, Float.class);
    }
}
