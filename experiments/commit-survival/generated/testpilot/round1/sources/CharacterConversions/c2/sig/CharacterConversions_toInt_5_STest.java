package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharacterConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // 1. Direct conversion from a Character – should return its Unicode code point.
        Character ch = 'A'; // Unicode 65
        int resultChar = CharacterConversions.toInt(ch, null);
        assertEquals(65, resultChar);

        // 2. Direct conversion from a String that represents a number.
        String numericString = "12345";
        int resultString = CharacterConversions.toInt(numericString, null);
        assertEquals(12345, resultString);

        // 3. Direct conversion from a Number (Integer).
        Integer intObj = 7;
        int resultInteger = CharacterConversions.toInt(intObj, null);
        assertEquals(7, resultInteger);

        // 4. Fallback to a Converter for an unsupported type.
        Object customObj = new Object();
        Converter mockConverter = mock(Converter.class);
        // Stub the converter to return 42 when asked to convert the custom object to Integer.
        when(mockConverter.convert(customObj, Integer.class)).thenReturn(42);
        int resultFallback = CharacterConversions.toInt(customObj, mockConverter);
        assertEquals(42, resultFallback);
        // Verify that the converter was indeed called once with the expected arguments.
        verify(mockConverter, times(1)).convert(customObj, Integer.class);
    }
}
