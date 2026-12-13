package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toByteArray_2_STest {

    @Test
    public void testToByteArray() {
        // Arrange – a CharBuffer containing known text
        CharBuffer source = CharBuffer.wrap("hello world");

        // Mock a Converter that knows how to turn a CharSequence into a UTF‑8 byte[]
        Converter converter = mock(Converter.class);
        // Mock the options so that getCharset() does not throw NPE
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(converter.getOptions()).thenReturn(options);

        // Stub the convert method to perform the actual UTF‑8 conversion
        when(converter.convert(any(CharSequence.class), eq(byte[].class)))
                .thenAnswer(invocation -> {
                    CharSequence cs = invocation.getArgument(0);
                    return cs.toString().getBytes(StandardCharsets.UTF_8);
                });

        // Act – invoke the method under test
        byte[] actual = CharBufferConversions.toByteArray(source, converter);

        // Assert – the result matches the UTF‑8 encoding of the original text
        byte[] expected = "hello world".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual);

        // Verify that the converter was called exactly once with the CharBuffer and byte[].class
        verify(converter, times(1)).convert(eq(source), eq(byte[].class));
        verifyNoMoreInteractions(converter);
    }
}
