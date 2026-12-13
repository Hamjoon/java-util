package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toString_2_STest {

    @Test
    public void testToString() {
        // ----- 1. When the source object is a char[] the method should return a new String -----
        char[] chars = new char[] {'h', 'e', 'l', 'l', 'o'};
        Converter mockConverter = Mockito.mock(Converter.class);

        String fromCharArray = CharArrayConversions.toString(chars, mockConverter);
        assertEquals("hello", fromCharArray);

        // The converter must not be invoked for a char[] source
        Mockito.verifyZeroInteractions(mockConverter);

        // ----- 2. When the source object is NOT a char[] the method should delegate to the Converter -----
        Integer notACharArray = 42;
        Converter delegatingConverter = Mockito.mock(Converter.class);
        Mockito.when(delegatingConverter.convert(String.class, notACharArray))
               .thenReturn("forty‑two");

        String fromOther = CharArrayConversions.toString(notACharArray, delegatingConverter);
        assertEquals("forty-two", fromOther);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(delegatingConverter).convert(String.class, notACharArray);
    }
}
