package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ByteArrayConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical use – conversion of a non‑null byte[] containing ASCII / UTF‑8 characters.</li>
 *   <li>Edge cases – null byte[], empty byte[], empty buffers, and charset variations.</li>
 *   <li>Error scenarios – passing an object that is not a {@code byte[]} and expecting a {@code ClassCastException}.</li>
 * </ul>
 *
 * The test class uses only the public API of {@link Converter},
 * {@link ConverterOptions}, and {@link StringUtilities} as required by the
 * assignment.  No mocking frameworks or external libraries are used.
 */
public class ByteArrayConversionsTest {

    /**
     * Helper that creates a {@link Converter} with the supplied {@link Charset}.
     */
    private static Converter createConverter(Charset charset) {
        // ConverterOptions is assumed to have a no‑arg constructor and a
        // {@code setCharset(Charset)} method (the real library provides this).
        ConverterOptions options = new ConverterOptions();
        options.setCharset(charset);
        return new Converter(options);
    }

    /*** toString ****************************************************************/

    @Test
    public void toString_ShouldReturnEmptyString_WhenByteArrayIsNull() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(null, conv);
        assertThat(result, is(StringUtilities.EMPTY));
    }

    @Test
    public void toString_ShouldConvertBytesUsingProvidedCharset() {
        byte[] data = "Café".getBytes(StandardCharsets.ISO_8859_1);
        Converter conv = createConverter(StandardCharsets.ISO_8859_1);
        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("Café", result);
    }

    @Test
    public void toString_ShouldReturnEmptyString_WhenByteArrayIsEmpty() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(new byte[0], conv);
        assertEquals("", result);
    }

    @Test(expected = ClassCastException.class)
    public void toString_ShouldThrowClassCastException_WhenInputIsNotByteArray() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toString("not a byte[]", conv);
    }

    /*** toByteBuffer *************************************************************/

    @Test
    public void toByteBuffer_ShouldWrapGivenByteArray() {
        byte[] data = {1, 2, 3, 4, 5};
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, conv);
        assertThat(buffer, notNullValue());
        assertThat(buffer.capacity(), is(data.length));
        byte[] extracted = new byte[data.length];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test(expected = ClassCastException.class)
    public void toByteBuffer_ShouldThrowClassCastException_WhenInputIsNotByteArray() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        ByteArrayConversions.toByteBuffer("oops", conv);
    }

    /*** toCharBuffer *************************************************************/

    @Test
    public void toCharBuffer_ShouldWrapStringReturnedByToString() {
        byte[] data = "Hello".getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        CharBuffer cb = ByteArrayConversions.toCharBuffer(data, conv);
        assertThat(cb.toString(), is("Hello"));
        assertThat(cb.length(), is(5));
    }

    @Test
    public void toCharBuffer_ShouldHandleEmptyByteArray() {
        byte[] data = new byte[0];
        Converter conv = createConverter(StandardCharsets.UTF_8);
        CharBuffer cb = ByteArrayConversions.toCharBuffer(data, conv);
        assertThat(cb.length(), is(0));
        assertThat(cb.toString(), is(""));
    }

    /*** toCharArray *************************************************************/

    @Test
    public void toCharArray_ShouldReturnCharArrayMatchingStringContent() {
        byte[] data = "JUnit".getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(data, conv);
        assertArrayEquals(new char[] {'J','U','N','I','T'}, chars);
    }

    @Test
    public void toCharArray_ShouldReturnEmptyArray_ForEmptyByteArray() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(new byte[0], conv);
        assertEquals(0, chars.length);
    }

    /*** toStringBuffer **********************************************************/

    @Test
    public void toStringBuffer_ShouldCreateStringBufferWithCorrectContent() {
        byte[] data = "buffer".getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        assertEquals("buffer", sb.toString());
        assertEquals(6, sb.length());
    }

    @Test
    public void toStringBuffer_ShouldHandleNullByteArray_AsEmptyStringBuffer() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuffer sb = ByteArrayConversions.toStringBuffer(null, conv);
        assertEquals(StringUtilities.EMPTY, sb.toString());
        assertEquals(0, sb.length());
    }

    /*** toStringBuilder *********************************************************/

    @Test
    public void toStringBuilder_ShouldCreateStringBuilderWithCorrectContent() {
        byte[] data = "builder".getBytes(StandardCharsets.UTF_8);
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        assertEquals("builder", sb.toString());
        assertEquals(7, sb.length());
    }

    @Test
    public void toStringBuilder_ShouldHandleEmptyByteArray_AsEmptyBuilder() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(new byte[0], conv);
        assertEquals("", sb.toString());
        assertEquals(0, sb.length());
    }

    /*** Additional negative test – ensure ClassCastException propagates for all
     *    conversion methods when the source object is not a byte[]. */
    @Test
    public void allMethods_ShouldThrowClassCastException_WhenSourceIsNotByteArray() {
        Converter conv = createConverter(StandardCharsets.UTF_8);
        Object notBytes = Integer.valueOf(42);

        // toByteBuffer
        try {
            ByteArrayConversions.toByteBuffer(notBytes, conv);
            fail("Expected ClassCastException for toByteBuffer");
        } catch (ClassCastException ignored) {}

        // toCharBuffer
        try {
            ByteArrayConversions.toCharBuffer(notBytes, conv);
            fail("Expected ClassCastException for toCharBuffer");
        } catch (ClassCastException ignored) {}

        // toCharArray
        try {
            ByteArrayConversions.toCharArray(notBytes, conv);
            fail("Expected ClassCastException for toCharArray");
        } catch (ClassCastException ignored) {}

        // toStringBuffer
        try {
            ByteArrayConversions.toStringBuffer(notBytes, conv);
            fail("Expected ClassCastException for toStringBuffer");
        } catch (ClassCastException ignored) {}

        // toStringBuilder
        try {
            ByteArrayConversions.toStringBuilder(notBytes, conv);
            fail("Expected ClassCastException for toStringBuilder");
        } catch (ClassCastException ignored) {}
    }
}
