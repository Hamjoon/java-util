package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a ByteBuffer containing the bytes for "xyz"
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[]{'x', 'y', 'z'});

        // Mock a Converter that knows how to turn a ByteBuffer into a CharBuffer
        Converter mockConverter = mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("xyz");
        when(mockConverter.convert(eq(byteBuffer), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);

        // Mock the ConverterOptions required by ByteBufferConversions (it asks for a charset)
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(byteBuffer, mockConverter);

        // Assert – the StringBuilder should contain the characters from the CharBuffer
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("xyz", result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(byteBuffer), eq(CharBuffer.class));
        verify(mockConverter, times(1)).getOptions();
        verifyNoMoreInteractions(mockConverter);
    }
}
