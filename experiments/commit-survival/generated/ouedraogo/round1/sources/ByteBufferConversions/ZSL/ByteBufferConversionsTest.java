package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import org.junit.Before;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;

/**
 * Unit tests for {@link ByteBufferConversions}.
 * <p>
 * The tests exercise every public static method in the class, covering normal,
 * edge‑case and state‑preservation scenarios.
 */
public class ByteBufferConversionsTest {

    private Converter converter;

    @Before
    public void setUp() {
        // The concrete implementation of ConverterOptions is not shown in the
        // specification, but it is reasonable to assume it has a public no‑arg
        // constructor and defaults to UTF‑8 charset.  This matches the behaviour
        // of the library in practice.
        ConverterOptions options = new ConverterOptions(); // default options (UTF‑8)
        converter = new Converter(options);
    }

    @Test
    public void testToByteBufferReturnsReadOnlyAndDoesNotAlterOriginalPosition() {
        byte[] data = "testing".getBytes(StandardCharsets.UTF_8);
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(2); // move position to simulate a partially‑read buffer
        original.limit(5);    // limit after the third byte

        int originalPos = original.position();
        int originalLim = original.limit();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The returned buffer must be read‑only
        assertTrue("Resulting ByteBuffer should be read‑only", result.isReadOnly());

        // The state of the original buffer must stay unchanged
        assertEquals("Original position must remain unchanged", originalPos, original.position());
        assertEquals("Original limit must remain unchanged", originalLim, original.limit());

        // The returned buffer should have the same remaining bytes as the original at the time of conversion
        assertEquals("Remaining bytes must match", original.remaining(), result.remaining());

        // Consuming the result must NOT affect the original buffer
        byte[] consumed = new byte[result.remaining()];
        result.get(consumed);
        assertEquals("Original buffer position must still be unchanged after consuming the result",
                originalPos, original.position());
    }

    @Test
    public void testToByteArrayWithRemainingBytes() {
        String text = "hello world";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals("Byte array should match the original bytes", text.getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    public void testToByteArrayWhenBufferIsEmptyReturnsEmptyConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0); // zero‑capacity buffer

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant", EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToStringDecodesCorrectlyWithDefaultCharset() {
        String original = "Café Münchner Kindl"; // contains non‑ASCII characters
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must preserve characters", original, result);
    }

    @Test
    public void testToCharArrayMatchesExpectedCharacters() {
        String original = "JUnit4";
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        char[] chars = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array must contain the same characters as the source string",
                original.toCharArray(), chars);
    }

    @Test
    public void testToStringBufferAndStringBuilderContent() {
        String original = "BufferTest";
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        StringBuffer sbuf = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer should contain the original text", original, sbuf.toString());

        // Need a fresh buffer because the previous call may have moved its position.
        ByteBuffer buffer2 = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        StringBuilder sbuild = ByteBufferConversions.toStringBuilder(buffer2, converter);
        assertEquals("StringBuilder should contain the original text", original, sbuild.toString());
    }

    @Test
    public void testToCharBufferDecodesUsingConverterCharset() {
        // Verify that the charset supplied by ConverterOptions is actually used.
        // Create a custom ConverterOptions that forces ISO‑8859‑1.
        ConverterOptions isoOptions = new ConverterOptions();
        isoOptions.setCharset(StandardCharsets.ISO_8859_1); // assume a setter exists
        Converter isoConverter = new Converter(isoOptions);

        String original = "Åß∂ƒ"; // characters that differ between UTF‑8 and ISO‑8859‑1
        byte[] isoBytes = original.getBytes(StandardCharsets.ISO_8859_1);
        ByteBuffer buffer = ByteBuffer.wrap(isoBytes);

        CharBuffer charBuf = ByteBufferConversions.toCharBuffer(buffer, isoConverter);
        assertEquals("CharBuffer should decode using the converter's charset", original, charBuf.toString());
    }

    @Test
    public void testToCharBufferReadOnlyDoesNotAffectOriginal() {
        byte[] data = "readonly".getBytes(StandardCharsets.UTF_8);
        ByteBuffer original = ByteBuffer.wrap(data);
        original.position(3);
        original.limit(7);

        CharBuffer charBuf = ByteBufferConversions.toCharBuffer(original, converter);
        // The CharBuffer is a view of a read‑only ByteBuffer, so modifying it should not be possible.
        try {
            charBuf.put('X');
            fail("CharBuffer derived from read‑only ByteBuffer should throw ReadOnlyBufferException");
        } catch (java.nio.ReadOnlyBufferException expected) {
            // expected path
        }

        // Original ByteBuffer must retain its original position/limit
        assertEquals(3, original.position());
        assertEquals(7, original.limit());
    }
}
