package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toString_2_STest {

    @Test
    public void testToString() {
        // ----- 1. Char array should be converted directly, without invoking the Converter -----
        char[] chars = new char[]{'h', 'e', 'l', 'l', 'o'};
        Converter mockConverter = Mockito.mock(Converter.class);

        String fromCharArray = CharArrayConversions.toString(chars, mockConverter);
        assertEquals("hello", fromCharArray);

        // No interaction with the mock is expected for a char[] input
        Mockito.verifyZeroInteractions(mockConverter);

        // ----- 2. Non‑char input should be delegated to the Converter -----
        Integer intValue = 42;
        // Stub the converter to return the expected String representation
        Mockito.when(mockConverter.convert(intValue, String.class)).thenReturn("42");

        String fromInteger = CharArrayConversions.toString(intValue, mockConverter);
        assertEquals("42", fromInteger);

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter).convert(intValue, String.class);
    }
}
