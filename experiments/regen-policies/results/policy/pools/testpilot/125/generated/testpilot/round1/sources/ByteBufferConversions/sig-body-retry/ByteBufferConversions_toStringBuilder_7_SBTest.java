package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteBufferConversions#toStringBuilder(Object, Converter)} method.
 */
public class ByteBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – create a mock Converter that returns a CharBuffer containing the expected text
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("hello world");
        ByteBuffer inputBuffer = ByteBuffer.wrap("hello world".getBytes(StandardCharsets.UTF_8));

        Mockito.when(mockConverter.convert(Mockito.eq(inputBuffer), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Act – invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(inputBuffer, mockConverter);

        // Assert – the StringBuilder should contain the same characters as the CharBuffer
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("StringBuilder content does not match expected value",
                     "hello world", result.toString());

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(inputBuffer, CharBuffer.class);
    }
}
