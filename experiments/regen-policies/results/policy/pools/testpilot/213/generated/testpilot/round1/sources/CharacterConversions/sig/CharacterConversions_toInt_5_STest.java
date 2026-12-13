package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // Use a mock Converter – it will be consulted only for types that
        // CharacterConversions cannot handle directly.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Direct conversion from a Character – should return the Unicode code point.
        assertEquals(65, CharacterConversions.toInt('A', mockConverter));

        // Direct conversion from a numeric String – should parse the integer value.
        assertEquals(123, CharacterConversions.toInt("123", mockConverter));

        // For an unknown type, CharacterConversions should delegate to the supplied Converter.
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Integer.class)).thenReturn(99);

        int converted = CharacterConversions.toInt(unknown, mockConverter);
        assertEquals(99, converted);

        // Verify that the mock Converter was indeed invoked for the unknown type.
        Mockito.verify(mockConverter).convert(unknown, Integer.class);
    }
}
