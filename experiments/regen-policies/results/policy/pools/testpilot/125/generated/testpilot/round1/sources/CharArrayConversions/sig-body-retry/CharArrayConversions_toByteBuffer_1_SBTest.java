package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – create a mock Converter that returns an Options object whose charset is UTF‑8
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Input – a simple char array
        char[] source = new char[] { 'h', 'e', 'l', 'l', 'o' };

        // Act – invoke the method under test
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);

        // Expected – encode the same char array with the same charset
        ByteBuffer expected = StandardCharsets.UTF_8.encode(CharBuffer.wrap(source));

        // Reset positions so that equals compares the full content
        expected.rewind();
        actual.rewind();

        // Assert – the two ByteBuffers must be equal (same remaining bytes, same order)
        assertEquals("ByteBuffer produced by toByteBuffer does not match expected encoding",
                     expected, actual);
    }
}
