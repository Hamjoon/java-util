package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.charset.StandardCharsets;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharBuffer_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @Mock
    private Charset mockCharset;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> charset
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(mockCharset);
    }

    /**
     * Creates a {@link ByteBuffer} that contains the bytes representing {@code input}
     * using the supplied {@code charset}.  The buffer's position/limit are left as
     * they would be after a normal write‑then‑flip sequence.
     */
    private static ByteBuffer toByteBuffer(Object input, Charset charset) {
        if (input == null) {
            return ByteBuffer.allocate(0);
        }
        if (input instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) input);
        }
        if (input instanceof ByteBuffer) {
            // Return a duplicate to avoid mutating the original in the test.
            return ((ByteBuffer) input).duplicate();
        }
        if (input instanceof CharSequence) {
            byte[] bytes = input.toString().getBytes(charset);
            return ByteBuffer.wrap(bytes);
        }
        throw new IllegalArgumentException("Unsupported test input type: " + input.getClass());
    }

    /**
     * Convenience wrapper that builds the expected {@link CharBuffer}
     * from a {@link String}.
     */
    private static CharBuffer expectedCharBuffer(String content) {
        return CharBuffer.wrap(content);
    }

    /**
     * Verifies that {@code ByteBufferConversions.toCharBuffer(Object, Converter)}
     * obtains a {@link ByteBuffer} via {@code toByteBuffer}, then decodes it
     * with the {@link Charset} supplied by the {@link ConverterOptions}.
     */
    @Test
    void testToCharBufferDecodesByteBuffer() {
        // GIVEN
        // the value to convert
        Object dummyInput = new Object();
        // "AB"
        ByteBuffer mockedBuffer = ByteBuffer.wrap(new byte[] { 65, 66 });
        CharBuffer expectedCharBuffer = CharBuffer.wrap(new char[] { 'A', 'B' });
        // Stub static method ByteBufferConversions.toByteBuffer(...)
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            // The static call inside the method under test should return our mocked buffer
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(dummyInput, mockConverter)).thenReturn(mockedBuffer);
            // Stub charset decoding
            when(mockCharset.decode(mockedBuffer)).thenReturn(expectedCharBuffer);
            // WHEN
            CharBuffer result = ByteBufferConversions.toCharBuffer(dummyInput, mockConverter);
            // THEN
            assertSame(expectedCharBuffer, result, "The returned CharBuffer should be the one produced by Charset.decode");
            // Verify interactions
            mockedStatic.verify(() -> ByteBufferConversions.toByteBuffer(dummyInput, mockConverter), times(1));
            verify(mockConverter, times(1)).getOptions();
            verify(mockOptions, times(1)).getCharset();
            verify(mockCharset, times(1)).decode(mockedBuffer);
        }
    }

    /**
     * Edge‑case: when the underlying {@link ByteBuffer} is empty,
     * the charset should still be asked to decode it and the result
     * (likely an empty {@link CharBuffer}) is returned.
     */
    @Test
    void testToCharBufferWithEmptyByteBuffer() {
        // GIVEN
        Object dummyInput = new Object();
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        CharBuffer emptyCharBuffer = CharBuffer.allocate(0);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(dummyInput, mockConverter)).thenReturn(emptyBuffer);
            when(mockCharset.decode(emptyBuffer)).thenReturn(emptyCharBuffer);
            // WHEN
            CharBuffer result = ByteBufferConversions.toCharBuffer(dummyInput, mockConverter);
            // THEN
            assertSame(emptyCharBuffer, result, "Empty ByteBuffer should produce the empty CharBuffer from Charset.decode");
        }
    }

    @Test
    @DisplayName("Valid conversion – byte[] input (UTF‑8)")
    void testValidConversion_ByteArray_Utf8() {
        // GIVEN
        // "Hello"
        byte[] source = new byte[] { 0x48, 0x65, 0x6C, 0x6C, 0x6F };
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("Hello");
        ByteBuffer mockedBuffer = ByteBuffer.wrap(source);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            // WHEN
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            // THEN
            assertSame(expected, result, "The decoded CharBuffer must match the expected value.");
            mockedStatic.verify(() -> ByteBufferConversions.toByteBuffer(source, mockConverter), times(1));
            verify(mockConverter, times(1)).getOptions();
            verify(mockOptions, times(1)).getCharset();
            verify(mockCharset, times(1)).decode(mockedBuffer);
        }
    }

    @Test
    @DisplayName("Valid conversion – ByteBuffer input (US‑ASCII)")
    void testValidConversion_ByteBuffer_Ascii() {
        // GIVEN
        // "world"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0x77, 0x6F, 0x72, 0x6C, 0x64 });
        Charset cs = StandardCharsets.US_ASCII;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("world");
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(source.duplicate());
            when(mockCharset.decode(source.duplicate())).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – String input (ISO‑8859‑1)")
    void testValidConversion_String_Iso88591() {
        // GIVEN
        String source = "Café";
        Charset cs = StandardCharsets.ISO_8859_1;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("Café");
        ByteBuffer mockedBuffer = toByteBuffer(source, cs);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – null input (UTF‑8) → empty CharBuffer")
    void testValidConversion_NullInput() {
        // GIVEN
        Object source = null;
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = CharBuffer.allocate(0);
        ByteBuffer mockedBuffer = ByteBuffer.allocate(0);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(null, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(null, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – empty byte[] input")
    void testValidConversion_EmptyByteArray() {
        // GIVEN
        byte[] source = new byte[] {};
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = CharBuffer.allocate(0);
        ByteBuffer mockedBuffer = ByteBuffer.wrap(source);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – empty String input")
    void testValidConversion_EmptyString() {
        // GIVEN
        String source = "";
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = CharBuffer.allocate(0);
        ByteBuffer mockedBuffer = toByteBuffer(source, cs);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – ByteBuffer with non‑zero position")
    void testValidConversion_ByteBufferWithPosition() {
        // GIVEN
        // leading zeros
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0, 0, 0x41, 0x42, 0x43 });
        // skip the two zero bytes
        source.position(2);
        Charset cs = StandardCharsets.US_ASCII;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("ABC");
        // contains remaining bytes only
        ByteBuffer toReturn = source.duplicate();
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(toReturn);
            when(mockCharset.decode(toReturn)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – UTF‑16LE byte array")
    void testValidConversion_Utf16LeByteArray() {
        // GIVEN
        // "Hi" in UTF‑16LE
        byte[] source = new byte[] { 0x48, 0x00, 0x69, 0x00 };
        Charset cs = StandardCharsets.UTF_16LE;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("Hi");
        ByteBuffer mockedBuffer = ByteBuffer.wrap(source);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – StringBuilder input")
    void testValidConversion_StringBuilder() {
        // GIVEN
        StringBuilder source = new StringBuilder("Test");
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("Test");
        ByteBuffer mockedBuffer = toByteBuffer(source, cs);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(mockedBuffer);
            when(mockCharset.decode(mockedBuffer)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – read‑only ByteBuffer")
    void testValidConversion_ReadOnlyByteBuffer() {
        // GIVEN
        // "abc"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0x61, 0x62, 0x63 }).asReadOnlyBuffer();
        Charset cs = StandardCharsets.US_ASCII;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("abc");
        ByteBuffer toReturn = source.duplicate();
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(toReturn);
            when(mockCharset.decode(toReturn)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Valid conversion – ByteBuffer with limited remaining")
    void testValidConversion_ByteBufferLimitedRemaining() {
        // GIVEN
        ByteBuffer source = ByteBuffer.allocate(10);
        // "def"
        source.put(new byte[] { 0x64, 0x65, 0x66 });
        // position=0, limit=3
        source.flip();
        Charset cs = StandardCharsets.US_ASCII;
        when(mockOptions.getCharset()).thenReturn(cs);
        CharBuffer expected = expectedCharBuffer("def");
        ByteBuffer toReturn = source.duplicate();
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenReturn(toReturn);
            when(mockCharset.decode(toReturn)).thenReturn(expected);
            CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);
            assertSame(expected, result);
        }
    }

    @Test
    @DisplayName("Invalid input – unsupported type (Date)")
    void testInvalidConversion_UnsupportedType() {
        // GIVEN
        java.util.Date source = new java.util.Date();
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            // Simulate the real implementation throwing IllegalArgumentException
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenThrow(new IllegalArgumentException("Unsupported type"));
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter));
            assertEquals("Unsupported type", ex.getMessage());
        }
    }

    @Test
    @DisplayName("Invalid input – unsupported primitive wrapper (Integer)")
    void testInvalidConversion_UnsupportedPrimitive() {
        // GIVEN
        Integer source = Integer.valueOf(123);
        Charset cs = StandardCharsets.UTF_8;
        when(mockOptions.getCharset()).thenReturn(cs);
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(source, mockConverter)).thenThrow(new IllegalArgumentException("Unsupported type"));
            assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter));
        }
    }

    @Test
    @DisplayName("Invalid input – null converter")
    void testInvalidConversion_NullConverter() {
        // GIVEN
        String source = "test";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, null));
    }

    @Test
    @DisplayName("Invalid input – null options in converter")
    void testInvalidConversion_NullOptions() {
        // GIVEN
        String source = "any";
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter));
    }
}
