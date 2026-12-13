package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a simple char array that should be encoded as UTF‑8
        char[] source = new char[] { 'a', 'b', 'c' };
        // Mock a Converter that returns an Options object whose charset is UTF‑8.
        // Use deep stubs so we can stub the chained call converter.getOptions().getCharset()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act: invoke the method under test
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);

        // Assert: the ByteBuffer should contain the UTF‑8 bytes for "abc"
        assertNotNull("Resulting ByteBuffer must not be null", result);
        // Prepare expected byte array
        byte[] expected = "abc".getBytes(StandardCharsets.UTF_8);
        // Ensure the buffer has the expected number of remaining bytes
        assertEquals("ByteBuffer should have the exact number of bytes", expected.length, result.remaining());
        // Compare each byte
        for (byte b : expected) {
            assertEquals("ByteBuffer content mismatch", b, result.get());
        }
        // After reading all bytes, the buffer should be exhausted
        assertEquals("ByteBuffer should be exhausted after reading all bytes", 0, result.remaining());
    }
}
