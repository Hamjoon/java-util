package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // 1. Direct conversion of a Character should return its Unicode code point.
        int charResult = CharacterConversions.toInt('A', null);
        assertEquals("Character 'A' should convert to its code point 65", 65, charResult);

        // 2. When the source object is not a Character, the provided Converter should be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate conversion of a numeric String to Integer via the mock.
        Mockito.when(mockConverter.convert("42", Integer.class)).thenReturn(42);

        int stringResult = CharacterConversions.toInt("42", mockConverter);
        assertEquals("String \"42\" should be converted to int 42 via the mock Converter", 42, stringResult);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert("42", Integer.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
