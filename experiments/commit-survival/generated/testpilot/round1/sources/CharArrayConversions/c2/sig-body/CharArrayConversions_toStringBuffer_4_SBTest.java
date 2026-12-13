package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toStringBuffer_4_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a mock Converter that converts any input to a known char[]
        Converter mockConverter = mock(Converter.class);
        char[] expectedChars = new char[] { 'a', 'b', 'c' };
        // The CharArrayConversions implementation will ask the converter to convert the
        // supplied object to a char[].class, so we stub that call.
        when(mockConverter.convert(any(), eq(char[].class))).thenReturn(expectedChars);

        // Act: invoke the method under test
        StringBuffer result = CharArrayConversions.toStringBuffer("any input", mockConverter);

        // Assert: the converter was called correctly
        verify(mockConverter, times(1)).convert(eq("any input"), eq(char[].class));

        // The returned StringBuffer should contain the characters supplied by the mock
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the converted char array",
                     new String(expectedChars), result.toString());

        // Ensure the returned object is indeed a StringBuffer (not a subclass or other type)
        assertTrue("Result should be an instance of StringBuffer", result instanceof StringBuffer);
    }
}
