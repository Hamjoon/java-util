package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toStringBuilder_5_STest {

    @Test
    public void testToStringBuilder() {
        // 1. Direct conversion of a char[] should produce a StringBuilder with the same characters.
        char[] chars = new char[] {'h', 'e', 'l', 'l', 'o'};
        StringBuilder sbFromChars = CharArrayConversions.toStringBuilder(chars, null);
        assertNotNull("Resulting StringBuilder should not be null for char[] input", sbFromChars);
        assertEquals("hello", sbFromChars.toString());

        // 2. For a type that CharArrayConversions does not handle directly,
        //    it should delegate to the provided Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder expected = new StringBuilder("converted");
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(StringBuilder.class)))
               .thenReturn(expected);

        StringBuilder sbFromConverter = CharArrayConversions.toStringBuilder(123, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter", expected, sbFromConverter);
        Mockito.verify(mockConverter).convert(123, StringBuilder.class);
    }
}
