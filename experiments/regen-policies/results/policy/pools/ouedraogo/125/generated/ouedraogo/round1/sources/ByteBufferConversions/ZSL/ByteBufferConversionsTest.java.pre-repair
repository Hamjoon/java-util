package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ByteBufferConversions}.
 * <p>
 * The tests cover every public static method in the class, exercising normal,
 * edge and error conditions while using only the APIs that are part of the
 * provided source or the declared public API of {@link Converter} and related
 * classes.
 * </p>
 */
public class ByteBufferConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private Charset testCharset = StandardCharsets.UTF_8;

    @Before
    public void setUp() {
        // Create a mock Converter that returns a mock ConverterOptions.
        // The mock Options returns a known Charset (UTF‑8) which is used by
        // toCharBuffer / toString / toStringBuilder / toStringBuffer.
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(testCharset);
    }

    /**
     * Verify that {@code toByteBuffer} returns a read‑only view of the supplied
     * ByteBuffer and does not mutate the original buffer's state.
     */
    @Test
    public void testToByteBufferCreatesReadOnlyView() {
        // Prepare a buffer with known state.
        ByteBuffer original = ByteBuffer.allocate(10);
        for (byte i = 0; i < 10; i++) {
            original.put(i);
        }
        // Set position and limit to non‑trivial values.
        original.position(2);
        original.limit(8);
        original.mark(); // mark at position 2

        // Call the method under test.
        ByteBuffer readOnly = ByteBufferConversions.toByteBuffer(original, mockConverter);

        // The returned buffer must be read‑only.
        assertTrue("Returned buffer must be read‑only", readOnly.isReadOnly());

        // The view must have the same content, position, limit and mark as the original at call time.
        assertEquals("Position should be copied", original.position(), readOnly.position());
        assertEquals("Limit should be copied", original.limit(), readOnly.limit());

        // Changing the original buffer's position after the call must NOT affect the view.
        original.position(5);
        assertEquals("View position must remain unchanged after original is mutated", 2, readOnly.position());

        // Verify that the underlying bytes are identical.
        byte[] expected = new byte[readOnly.remaining()];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = original.get(original.position() + i);
        }
        byte[] actual = new byte[readOnly.remaining()];
        readOnly.get(actual);
        assertArrayEquals("Content of the read‑only view must match original", expected, actual);
    }

    /**
     * {@code toByteArray} should return the shared EMPTY_BYTE_ARRAY constant when the
     * supplied buffer has no remaining bytes.
     */
    @Test
    public void testToByteArrayEmptyBufferReturnsEmptyConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(empty, mockConverter);
        assertSame("Empty buffer must return EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    /**
     * Verify that {@code toByteArray} copies only the remaining bytes from the buffer.
     */
    @Test
    public void testToByteArrayCopiesRemainingBytes() {
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // Move position so that only a subset is remaining.
        buffer.position(2); // remaining = {30,40,50}
        byte[] result = ByteBufferConversions.toByteArray(buffer, mockConverter);
        byte[] expected = new byte[] {30, 40, 50};
        assertArrayEquals("Result should contain only the remaining bytes", expected, result);
    }

    /**
     * {@code toCharBuffer} must decode the bytes using the Charset supplied by
     * {@link ConverterOptions#getCharset()}.
     */
    @Test
    public void testToCharBufferDecodesUsingCharset() {
        String original = "Café ☕";
        ByteBuffer encoded = testCharset.encode(original);
        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(encoded, mockConverter);
        assertEquals("Decoded CharBuffer must equal original string", original, charBuffer.toString());
    }

    /**
     * {@code toString} is a thin wrapper around {@code toCharBuffer}.
     */
    @Test
    public void testToStringProducesExpectedString() {
        String text = "JUnit‑Test";
        ByteBuffer buffer = testCharset.encode(text);
        String result = ByteBufferConversions.toString(buffer, mockConverter);
        assertEquals("toString should return the decoded string", text, result);
    }

    /**
     * Verify that {@code toCharArray} returns a correctly sized char array with
     * the same characters as the source.
     */
    @Test
    public void testToCharArrayMatchesSourceCharacters() {
        String source = "ArrayChars";
        ByteBuffer buffer = testCharset.encode(source);
        char[] chars = ByteBufferConversions.toCharArray(buffer, mockConverter);
        assertArrayEquals("Char array must match source characters",
                source.toCharArray(), chars);
    }

    /**
     * {@code toStringBuffer} must produce a {@link StringBuffer} containing the
     * decoded text.
     */
    @Test
    public void testToStringBufferContent() {
        String payload = "StringBufferContent";
        ByteBuffer buffer = testCharset.encode(payload);
        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, mockConverter);
        assertEquals("StringBuffer should contain the decoded string", payload, sb.toString());
    }

    /**
     * {@code toStringBuilder} must produce a {@link StringBuilder} containing the
     * decoded text.
     */
    @Test
    public void testToStringBuilderContent() {
        String payload = "StringBuilderContent";
        ByteBuffer buffer = testCharset.encode(payload);
        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, mockConverter);
        assertEquals("StringBuilder should contain the decoded string", payload, sb.toString());
    }

    /**
     * Edge case: when the ByteBuffer has its position set to its limit,
     * {@code toByteArray} should still return the EMPTY_BYTE_ARRAY constant.
     */
    @Test
    public void testToByteArrayWhenPositionEqualsLimit() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{1, 2, 3});
        buffer.position(buffer.limit()); // No remaining bytes
        byte[] result = ByteBufferConversions.toByteArray(buffer, mockConverter);
        assertSame("No remaining bytes should yield EMPTY_BYTE_ARRAY",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    /**
     * Ensure that the CharBuffer returned by {@code toCharBuffer} is read‑only
     * (cannot be modified) – this is a property of the CharBuffer produced by
     * {@link Charset#decode(ByteBuffer)}.
     */
    @Test
    public void testCharBufferIsReadOnly() {
        String text = "Immutable";
        ByteBuffer buffer = testCharset.encode(text);
        CharBuffer cb = ByteBufferConversions.toCharBuffer(buffer, mockConverter);
        assertTrue("CharBuffer from Charset.decode should be read‑only", cb.isReadOnly());
        // Attempting to modify should throw ReadOnlyBufferException.
        try {
            cb.put(0, 'X');
            fail("Expected ReadOnlyBufferException when modifying CharBuffer");
        } catch (java.nio.ReadOnlyBufferException ignored) {
            // Expected path
        }
    }
}
