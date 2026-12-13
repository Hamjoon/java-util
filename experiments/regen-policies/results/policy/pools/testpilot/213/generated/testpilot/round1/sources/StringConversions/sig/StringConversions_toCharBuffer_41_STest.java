package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toCharBuffer_41_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        // Define behavior for an unsupported type (Integer) – the converter should be invoked.
        CharBuffer convertedBuffer = CharBuffer.wrap("converted");
        when(mockConverter.convert(CharBuffer.class, 42)).thenReturn(convertedBuffer);

        // Act & Assert

        // 1. Null input should return null (converter should not be invoked).
        assertNull(StringConversions.toCharBuffer(null, mockConverter));
        verify(mockConverter, never()).convert(any(), any());

        // 2. Input already a CharBuffer should be returned unchanged.
        CharBuffer originalBuffer = CharBuffer.wrap("original");
        CharBuffer resultBuffer = StringConversions.toCharBuffer(originalBuffer, mockConverter);
        assertSame("Should return the same CharBuffer instance", originalBuffer, resultBuffer);
        verify(mockConverter, never()).convert(any(), any());

        // 3. CharSequence (String) should be wrapped into a CharBuffer with identical content.
        String str = "hello world";
        CharBuffer fromString = StringConversions.toCharBuffer(str, mockConverter);
        assertNotNull(fromString);
        assertEquals("Content should match the original string", str, fromString.toString());
        verify(mockConverter, never()).convert(any(), any());

        // 4. char[] should be wrapped into a CharBuffer with identical content.
        char[] chars = new char[] { 'a', 'b', 'c', 'd' };
        CharBuffer fromArray = StringConversions.toCharBuffer(chars, mockConverter);
        assertNotNull(fromArray);
        assertEquals("abcd", fromArray.toString());
        verify(mockConverter, never()).convert(any(), any());

        // 5. An unsupported type should delegate to the provided Converter.
        CharBuffer fromInteger = StringConversions.toCharBuffer(42, mockConverter);
        assertNotNull(fromInteger);
        assertEquals("converted", fromInteger.toString());
        verify(mockConverter, times(1)).convert(CharBuffer.class, 42);
    }
}
