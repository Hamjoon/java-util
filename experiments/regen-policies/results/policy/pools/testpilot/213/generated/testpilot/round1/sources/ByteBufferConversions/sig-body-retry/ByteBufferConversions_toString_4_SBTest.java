package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ByteBuffer containing the bytes of "hello"
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[]{'h', 'e', 'l', 'l', 'o'});

        // Mock a Converter that will be asked to convert the ByteBuffer to a CharBuffer
        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("hello");

        // Mock ConverterOptions to avoid NPE inside ByteBufferConversions
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(converter.getOptions()).thenReturn(options);

        // Stub the convert method – the exact signature used by ByteBufferConversions is
        // Converter.convert(Object from, Class<T> toClass). We match the arguments we expect.
        when(converter.convert(eq(byteBuffer), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        String result = ByteBufferConversions.toString(byteBuffer, converter);

        // Assert: the result should be the string representation of the CharBuffer we supplied
        assertEquals("hello", result);

        // Verify that the converter was called exactly once with the expected arguments
        verify(converter, times(1)).convert(eq(byteBuffer), eq(CharBuffer.class));
        verify(converter, times(1)).getOptions();
        verifyNoMoreInteractions(converter);
    }
}
