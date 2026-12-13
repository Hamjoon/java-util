package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toStringBuffer_4_STest {

    @Test
    public void testToStringBuffer() {
        // 1. Char array should be converted directly without using the Converter
        char[] chars = new char[] { 'a', 'b', 'c' };
        StringBuffer sbFromChars = CharArrayConversions.toStringBuffer(chars, null);
        assertNotNull("Result should not be null for char[] input", sbFromChars);
        assertEquals("abc", sbFromChars.toString());

        // 2. A plain String should be turned into a StringBuffer (no Converter needed)
        String sourceString = "hello world";
        StringBuffer sbFromString = CharArrayConversions.toStringBuffer(sourceString, null);
        assertNotNull("Result should not be null for String input", sbFromString);
        assertEquals(sourceString, sbFromString.toString());

        // 3. When a non‑char/String object is supplied, the provided Converter must be used.
        //    We'll mock the Converter to return a specific StringBuffer.
        Converter mockConverter = mock(Converter.class);
        Integer sourceInt = 42;
        StringBuffer mockedResult = new StringBuffer("converted42");
        when(mockConverter.convert(sourceInt, StringBuffer.class)).thenReturn(mockedResult);

        StringBuffer sbFromInt = CharArrayConversions.toStringBuffer(sourceInt, mockConverter);
        // Verify that the mock was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(sourceInt, StringBuffer.class);
        // The method should return the exact object supplied by the mock
        assertSame("The returned StringBuffer should be the mock's result", mockedResult, sbFromInt);
    }
}
