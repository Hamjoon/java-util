package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
// The classes below are part of the library; they are imported for test compilation.
import java.nio.CharBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuffer_Test {

    /**
     * The converter used by all test cases.
     */
    private Converter converter;

    /**
     * The converter used by the simple (non‑mock) test cases.
     */
    private Converter defaultConverter;

    /* -------------------------------------------------------------
     *  Helper class for parameterised test arguments
     * ------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Object source;

        // may be null – test will substitute default
        final Converter converter;

        final StringBuffer expected;

        final String description;

        ArgumentsHolder(Object source, Converter converter, StringBuffer expected, String description) {
            this.source = source;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh Converters for each test to avoid cross‑test state.
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
        defaultConverter = null;
    }

    private static Stream<ArgumentsHolder> happyPathProvider() {
        return Stream.of(// String input
        new ArgumentsHolder("hello", null, new StringBuffer("hello"), "String input should be wrapped unchanged."), // CharBuffer input
        new ArgumentsHolder(CharBuffer.wrap("CharBuffer content"), null, new StringBuffer("CharBuffer content"), "CharBuffer input should be wrapped unchanged."), // char[] input
        new ArgumentsHolder(new char[] { 'a', 'b', 'c' }, null, new StringBuffer("abc"), "char[] input should be converted to the same characters."), // StringBuilder input
        new ArgumentsHolder(new StringBuilder("builder"), null, new StringBuffer("builder"), "StringBuilder input should be converted correctly."), // Empty String
        new ArgumentsHolder("", null, new StringBuffer(""), "Empty String should produce an empty StringBuffer."), // Empty char[]
        new ArgumentsHolder(new char[] {}, null, new StringBuffer(""), "Empty char[] should produce an empty StringBuffer."), // Null source (converter also null)
        new ArgumentsHolder(null, null, new StringBuffer(""), "Null source should result in an empty StringBuffer."));
    }

    @Test
    void toStringBuffer_fromString_returnsEquivalentStringBuffer() {
        // GIVEN
        String source = "Hello, world!";
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(source, result.toString(), "StringBuffer content should match the original String");
    }

    @Test
    void toStringBuffer_fromCharBuffer_returnsEquivalentStringBuffer() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBuffer content");
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuffer should contain the same characters as the CharBuffer");
    }

    @Test
    void toStringBuffer_fromNull_returnsEmptyStringBuffer() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null even for null input");
        assertEquals(0, result.length(), "StringBuffer should be empty when the source object is null");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("happyPathProvider")
    void toStringBuffer_happyPath(Object source, Converter converter, StringBuffer expected, String description) {
        // Use the supplied converter if non‑null, otherwise the default one.
        Converter conv = (converter != null) ? converter : defaultConverter;
        StringBuffer result = CharArrayConversions.toStringBuffer(source, conv);
        assertNotNull(result, "Result must never be null");
        assertEquals(expected.toString(), result.toString(), "StringBuffer content does not match expectation");
    }

    @Test
    void toStringBuffer_ByteBufferWithConverter_returnsDecodedString() {
        // GIVEN
        ByteBuffer src = ByteBuffer.wrap("world".getBytes(StandardCharsets.UTF_8));
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(src), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("world"));
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(src, mock);
        // THEN
        assertNotNull(result);
        assertEquals("world", result.toString(), "ByteBuffer should be converted to the decoded text");
        verify(mock).convert(eq(src), eq(CharBuffer.class));
    }

    @Test
    void toStringBuffer_EmptyByteBufferWithConverter_returnsEmptyString() {
        // GIVEN
        ByteBuffer src = ByteBuffer.allocate(0);
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(src), eq(CharBuffer.class))).thenReturn(CharBuffer.allocate(0));
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(src, mock);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.length(), "Empty ByteBuffer should yield an empty StringBuffer");
        verify(mock).convert(eq(src), eq(CharBuffer.class));
    }

    @Test
    void toStringBuffer_ByteBufferWithoutConverter_throwsNPE() {
        // GIVEN
        ByteBuffer src = ByteBuffer.wrap("data".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(src, null), "A null Converter for ByteBuffer input must cause NPE");
    }

    @Test
    void toStringBuffer_byteArrayWithoutConverter_throwsNPE() {
        // GIVEN
        byte[] src = new byte[] { 65, 66, 67 };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(src, null), "A null Converter for byte[] input must cause NPE");
    }

    @Test
    void toStringBuffer_unsupportedSource_throwsIllegalArgumentException() {
        // GIVEN
        Integer src = Integer.valueOf(42);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuffer(src, defaultConverter), "Unsupported source type should trigger IllegalArgumentException");
    }

    @Test
    void toStringBuffer_converterReturnsNull_throwsNPE() {
        // GIVEN
        char[] src = new char[] { 'a' };
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(src), eq(CharBuffer.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(src, mock), "Converter returning null should cause NPE in StringBuffer constructor");
    }

    @Test
    void toStringBuffer_converterThrowsRuntimeException_propagates() {
        // GIVEN
        byte[] src = new byte[] { 68, 69 };
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(src), eq(CharBuffer.class))).thenThrow(new RuntimeException("conversion failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuffer(src, mock), "RuntimeException from Converter must propagate");
        assertEquals("conversion failure", ex.getMessage());
    }

    @Test
    void toStringBuffer_converterThrowsCheckedExceptionWrapped_propagates() {
        // GIVEN
        ByteBuffer src = ByteBuffer.wrap("oops".getBytes(StandardCharsets.UTF_8));
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(src), eq(CharBuffer.class))).thenThrow(new RuntimeException("checked conversion error"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuffer(src, mock), "Checked exception wrapped as RuntimeException must propagate");
        assertEquals("checked conversion error", ex.getMessage());
    }

    @Test
    void toStringBuffer_nullSourceWithThrowingConverter_returnsEmptyStringBuffer() {
        // GIVEN
        Converter mock = mock(Converter.class);
        // The converter should never be called; we verify this later.
        // No stubbing needed.
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(null, mock);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.length(), "Null source should produce an empty StringBuffer even if converter would throw");
        verifyNoInteractions(mock);
    }

    @Test
    void toStringBuffer_largeCharArray_length1000() {
        // GIVEN
        // default '\u0000' values
        char[] src = new char[1000];
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(src, defaultConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1000, result.length(), "StringBuffer length must match the source char array length");
        // Verify that every character is the default '\u0000'
        for (int i = 0; i < result.length(); i++) {
            assertEquals('\u0000', result.charAt(i), "Character at position " + i + " should be '\\u0000'");
        }
    }
}