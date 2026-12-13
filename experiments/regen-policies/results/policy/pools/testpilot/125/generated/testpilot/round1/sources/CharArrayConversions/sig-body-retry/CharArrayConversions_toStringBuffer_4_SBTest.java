package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that knows how to convert a char[] to a CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        char[] source = new char[]{'h', 'e', 'l', 'l', 'o'};
        CharBuffer expectedCharBuffer = CharBuffer.wrap(source);
        Mockito.when(mockConverter.convert(source, CharBuffer.class)).thenReturn(expectedCharBuffer);

        // Act – invoke the method under test
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);

        // Assert – verify the result is a new StringBuffer containing the expected characters
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("Resulting StringBuffer should contain the converted characters",
                     "hello", result.toString());

        // The returned StringBuffer must be a distinct object (not the same as the CharBuffer)
        assertNotSame("Returned StringBuffer should be a new instance, not the CharBuffer itself",
                      expectedCharBuffer, result);
    }
}
