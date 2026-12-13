package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class CharArrayConversions_toStringBuilder_5_STest {

    @Test
    public void testToStringBuilder() {
        // Create a mock Converter – the CharArrayConversions implementation should not need it
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a char[] to a StringBuilder
        char[] chars = new char[] {'a', 'b', 'c'};
        StringBuilder sbFromChars = CharArrayConversions.toStringBuilder(chars, mockConverter);
        assertNotNull("Resulting StringBuilder should not be null", sbFromChars);
        assertEquals("abc", sbFromChars.toString());

        // 2. Convert a String to a StringBuilder
        String inputString = "hello world";
        StringBuilder sbFromString = CharArrayConversions.toStringBuilder(inputString, mockConverter);
        assertNotNull("Resulting StringBuilder should not be null", sbFromString);
        assertEquals(inputString, sbFromString.toString());

        // Verify that the mock Converter was never invoked – the conversion is handled directly
        // Using verifyNoInteractions which is available in recent Mockito versions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
