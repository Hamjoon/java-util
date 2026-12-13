package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringConversions#toByteBuffer(Object, Converter)}.
 * The original test failed with a NullPointerException because the mocked
 * {@link Converter} returned {@code null} for {@code getOptions()}.  The
 * method under test accesses {@code converter.getOptions().getCharset()},
 * so we must provide a non‑null {@link ConverterOptions} that returns a
 * charset (UTF‑8 in this case).
 */
public class StringConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // -----------------------------------------------------------------
        // Arrange – a mock Converter that returns a mock ConverterOptions
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // --------------------------------------------------------------
        // 1. byte[] input should be wrapped directly
        // --------------------------------------------------------------
        byte[] bytes = new byte[] {1, 2, 3, 4};
        Object result1 = StringConversions.toByteBuffer(bytes, converter);
        assertTrue("Result should be a ByteBuffer", result1 instanceof ByteBuffer);
        ByteBuffer bb1 = (ByteBuffer) result1;
        // read the bytes that are actually in the buffer
        byte[] actualBytes1 = new byte[bb1.remaining()];
        bb1.get(actualBytes1);
        assertArrayEquals("ByteBuffer should contain the original byte array", bytes, actualBytes1);

        // --------------------------------------------------------------
        // 2. ByteBuffer input should be returned unchanged (same instance)
        // --------------------------------------------------------------
        ByteBuffer original = ByteBuffer.allocate(8);
        original.putLong(0x0102030405060708L);
        original.flip(); // prepare for reading
        Object result2 = StringConversions.toByteBuffer(original, converter);
        assertSame("ByteBuffer input should be returned unchanged", original, result2);

        // --------------------------------------------------------------
        // 3. String input should be converted to UTF‑8 bytes
        // --------------------------------------------------------------
        String text = "Hello, 世界";
        Object result3 = StringConversions.toByteBuffer(text, converter);
        assertTrue("Result should be a ByteBuffer for String input", result3 instanceof ByteBuffer);
        ByteBuffer bb3 = (ByteBuffer) result3;
        byte[] expected = text.getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb3.remaining()];
        bb3.get(actual);
        assertArrayEquals("ByteBuffer should contain UTF‑8 bytes of the string", expected, actual);

        // --------------------------------------------------------------
        // 4. null input should yield null
        // --------------------------------------------------------------
        assertNull("Null input should return null", StringConversions.toByteBuffer(null, converter));
    }
}
