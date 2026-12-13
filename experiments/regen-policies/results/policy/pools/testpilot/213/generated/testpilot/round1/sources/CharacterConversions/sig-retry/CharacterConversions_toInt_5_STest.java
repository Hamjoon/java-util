package com.cedarsoftware.util.convert;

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

        // For a String, CharacterConversions delegates to the supplied Converter.
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        assertEquals(123, CharacterConversions.toInt("123", mockConverter));
        Mockito.verify(mockConverter).convert("123", Integer.class);

        // For an unknown type, CharacterConversions should delegate to the supplied Converter.
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Integer.class)).thenReturn(99);

        int converted = CharacterConversions.toInt(unknown, mockConverter);
        assertEquals(99, converted);

        // Verify that the mock Converter was indeed invoked for the unknown type.
        Mockito.verify(mockConverter).convert(unknown, Integer.class);
    }
}
