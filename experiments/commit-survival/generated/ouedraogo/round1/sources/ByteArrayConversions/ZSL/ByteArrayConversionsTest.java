package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 tests for {@link ByteArrayConversions}.
 */
public class ByteArrayConversionsTest {

    /**
     * Helper method to create a {@link Converter} that returns the supplied charset via its options.
     */
    private Converter createConverterWithCharset(final Charset charset) {
        // Converter is a final class with a constructor that takes ConverterOptions.
        // Since we do not have the concrete implementation of ConverterOptions,
        // we use a simple anonymous subclass of ConverterOptions (if possible) or
        // reflection to set the charset. The safest approach here is to use a
        // real Converter instance with default options and then rely on the
        // default charset (UTF‑8). For tests that need a different charset we
        // employ Mockito to mock the behaviour.
        //
        // NOTE: The library does not expose a public setter for charset, therefore
        // we use Mockito for the non‑UTF‑8 case. Mockito is allowed because
        // Converter is a concrete final class (not abstract/interface).
        try {
            // Attempt to construct a real Converter with default options.
            // If the constructor throws because we cannot supply options,
            // fall back to a mock.
            return new Converter(new ConverterOptions());
        } catch (Throwable t) {
            // Fallback: mock Converter and its options.
            Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
            ConverterOptions mockOptions = org.mockito.Mockito.mock(ConverterOptions.class);
            org.mockito.Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
            org.mockito.Mockito.when(mockOptions.getCharset()).thenReturn(charset);
            return mockConverter;
        }
    }

    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] input = null;
        String result = ByteArrayConversions.toString(input, converter);
        assertThat(result, is(StringUtilities.EMPTY));
        assertThat(result.length(), is(0));
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] input = new byte[0];
        String result = ByteArrayConversions.toString(input, converter);
        assertThat(result, is(""));
        assertThat(result.length(), is(0));
    }

    @Test
    public void testToString_AsciiBytes_UTF8Charset() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] input = "Hello World".getBytes(Charset.forName("UTF-8"));
        String result = ByteArrayConversions.toString(input, converter);
        assertThat(result, is("Hello World"));
    }

    @Test
    public void testToString_NonAsciiBytes_ISO88591Charset() {
        // Use a character that differs between UTF‑8 and ISO‑8859‑1 when encoded.
        // The character 'ñ' (U+00F1) is a single byte 0xF1 in ISO‑8859‑1,
        // but two bytes (0xC3 0xB1) in UTF‑8.
        Charset iso = Charset.forName("ISO-8859-1");
        byte[] input = "ñ".getBytes(iso);
        // Mock a Converter that reports ISO‑8859‑1 as its charset.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        ConverterOptions mockOptions = org.mockito.Mockito.mock(ConverterOptions.class);
        org.mockito.Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        org.mockito.Mockito.when(mockOptions.getCharset()).thenReturn(iso);

        String result = ByteArrayConversions.toString(input, mockConverter);
        assertThat(result, is("ñ"));
        // Verify that the length is 1 (a single Unicode code point)
        assertThat(result.length(), is(1));
    }

    @Test
    public void testToByteBuffer_WrapsArrayCorrectly() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertNotNull(buffer);
        assertThat(buffer.capacity(), is(data.length));
        assertThat(buffer.position(), is(0));
        // Verify content
        byte[] extracted = new byte[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test
    public void testToCharBuffer_UsesStringConversion() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] data = "abc".getBytes(Charset.forName("UTF-8"));
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, converter);
        assertNotNull(charBuffer);
        assertThat(charBuffer.toString(), is("abc"));
        // Ensure the buffer is correctly positioned
        assertThat(charBuffer.position(), is(0));
        assertThat(charBuffer.remaining(), is(3));
    }

    @Test
    public void testToCharArray_ProducesCorrectArray() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] data = "JUnit".getBytes(Charset.forName("UTF-8"));
        char[] chars = ByteArrayConversions.toCharArray(data, converter);
        assertArrayEquals(new char[]{'J', 'u', 'n', 'i', 't'}, chars);
    }

    @Test
    public void testToStringBuffer_ContentMatchesString() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] data = "StringBuffer".getBytes(Charset.forName("UTF-8"));
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, converter);
        assertNotNull(sb);
        assertThat(sb.toString(), is("StringBuffer"));
        // Mutate to ensure it's a real mutable buffer
        sb.append("-test");
        assertThat(sb.toString(), is("StringBuffer-test"));
    }

    @Test
    public void testToStringBuilder_ContentMatchesString() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));
        byte[] data = "StringBuilder".getBytes(Charset.forName("UTF-8"));
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, converter);
        assertNotNull(sb);
        assertThat(sb.toString(), is("StringBuilder"));
        // Mutate to ensure it's a real mutable builder
        sb.append("-xyz");
        assertThat(sb.toString(), is("StringBuilder-xyz"));
    }

    @Test
    public void testAllConversions_WithEmptyAndNullArrays() {
        Converter converter = createConverterWithCharset(Charset.forName("UTF-8"));

        // Null array
        assertThat(ByteArrayConversions.toString(null, converter), is(StringUtilities.EMPTY));
        assertThat(ByteArrayConversions.toCharArray(null, converter).length, is(0));
        assertThat(ByteArrayConversions.toCharBuffer(null, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toStringBuffer(null, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toStringBuilder(null, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toByteBuffer(null, converter).capacity(), is(0));

        // Empty array
        byte[] empty = new byte[0];
        assertThat(ByteArrayConversions.toString(empty, converter), is(""));
        assertThat(ByteArrayConversions.toCharArray(empty, converter).length, is(0));
        assertThat(ByteArrayConversions.toCharBuffer(empty, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toStringBuffer(empty, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toStringBuilder(empty, converter).toString(), is(""));
        assertThat(ByteArrayConversions.toByteBuffer(empty, converter).capacity(), is(0));
    }
}
