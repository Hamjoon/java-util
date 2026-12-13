package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a mock Converter that knows how to convert a String to a CharBuffer
        Converter converter = Mockito.mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("converted-value");
        Mockito.when(converter.convert("source-value", CharBuffer.class))
               .thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder("source-value", converter);

        // Assert: the result should contain the characters from the CharBuffer returned by the mock
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("converted-value", result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert("source-value", CharBuffer.class);
    }
}
