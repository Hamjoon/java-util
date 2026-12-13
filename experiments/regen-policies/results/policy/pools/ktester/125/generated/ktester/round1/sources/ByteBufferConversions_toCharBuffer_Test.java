package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.stream.Stream;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharBuffer_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real ConverterOptions class is abstract, so we use a mocked
        // Converter that returns a concrete Charset (UTF‑8) via its options.
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        converter = mockConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but nullify the reference for good measure.
        converter = null;
    }

    /**
     * Supplies a stream of valid conversion scenarios.
     * Each argument consists of:
     *   - the source object (String, byte[], or ByteBuffer)
     *   - the expected textual content of the resulting CharBuffer
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validConversionProvider() {
        return Stream.of(// String source
        org.junit.jupiter.params.provider.Arguments.of("test", "test"), // byte[] source (UTF‑8)
        org.junit.jupiter.params.provider.Arguments.of("world".getBytes(StandardCharsets.UTF_8), "world"), // ByteBuffer source
        org.junit.jupiter.params.provider.Arguments.of(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)), "hello"));
    }

    /**
     * Helper to create a mock Converter with a configurable Charset (may be null).
     */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(charset);
        return mockConverter;
    }

    /**
     * Verify that a plain String is correctly turned into a CharBuffer.
     */
    @Test
    void toCharBuffer_fromString_returnsCorrectCharBuffer() {
        String source = "Hello, World!";
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer must not be null");
        assertEquals(source, result.toString(), "CharBuffer content should match the original String");
    }

    /**
     * Verify that a UTF‑8 encoded byte[] is correctly decoded.
     */
    @Test
    void toCharBuffer_fromByteArray_returnsCorrectCharBuffer() {
        byte[] source = "ByteArray".getBytes(StandardCharsets.UTF_8);
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("ByteArray", result.toString());
    }

    /**
     * Verify that an empty byte[] yields an empty CharBuffer.
     */
    @Test
    void toCharBuffer_fromEmptyByteArray_returnsEmptyCharBuffer() {
        // imported from ArrayUtilities
        byte[] source = EMPTY_BYTE_ARRAY;
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals(0, result.length(), "CharBuffer should be empty for an empty byte array");
    }

    /**
     * Verify that a ByteBuffer input is correctly decoded.
     */
    @Test
    void toCharBuffer_fromByteBuffer_returnsCorrectCharBuffer() {
        ByteBuffer source = ByteBuffer.wrap("ByteBuffer".getBytes(StandardCharsets.UTF_8));
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("ByteBuffer", result.toString());
    }

    /**
     * Verify that a null source produces an empty CharBuffer (the conversion utility treats null as empty).
     */
    @Test
    void toCharBuffer_fromNull_returnsEmptyCharBuffer() {
        CharBuffer result = ByteBufferConversions.toCharBuffer(null, converter);
        assertNotNull(result);
        assertEquals(0, result.length(), "CharBuffer should be empty when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] Convert {0} → CharBuffer containing \"{1}\"")
    @MethodSource("validConversionProvider")
    void toCharBuffer_validConversions(Object source, String expected) {
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.toString(), () -> "Expected CharBuffer to contain \"" + expected + "\"");
    }

    @Test
    void toCharBuffer_nullSource_throwsNullPointerException() {
        // According to the JSON spec, a null source should be forwarded to toByteBuffer,
        // which is expected to throw NPE. We assert that the NPE propagates.
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(null, converter), "Null source should cause NullPointerException");
    }

    @Test
    void toCharBuffer_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer("any", null), "Null converter should cause NullPointerException");
    }

    @Test
    void toCharBuffer_converterWithNullOptions_throwsNullPointerException() {
        // Mock a Converter whose getOptions() returns null.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer("sample", mockConverter), "Converter with null options should cause NullPointerException");
    }

    @Test
    void toCharBuffer_converterWithNullCharset_throwsNullPointerException() {
        // Charset inside options is null.
        Converter mockConverter = mockConverterWithCharset(null);
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer("sample", mockConverter), "Converter with null charset should cause NullPointerException");
    }

    @Test
    void toCharBuffer_unsupportedSource_throwsIllegalArgumentException() {
        // not a String, byte[], or ByteBuffer
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharBuffer(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toCharBuffer_unsupportedCharsetDuringDecode_throwsUnsupportedCharsetException() {
        // Mock a Charset whose decode method throws UnsupportedCharsetException.
        Charset mockCharset = mock(Charset.class);
        when(mockCharset.decode(any(ByteBuffer.class))).thenThrow(new UnsupportedCharsetException("unsupported"));
        Converter mockConverter = mockConverterWithCharset(mockCharset);
        ByteBuffer source = ByteBuffer.wrap("data".getBytes(StandardCharsets.UTF_8));
        assertThrows(UnsupportedCharsetException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter), "Decoding with an unsupported charset should throw UnsupportedCharsetException");
    }

    @Test
    void toCharBuffer_toByteBufferThrows_propagatesException() {
        // Mock the static method ByteBufferConversions.toByteBuffer to throw NPE.
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            // When toByteBuffer is called with any args, throw NPE.
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(any(), any())).thenThrow(new NullPointerException("simulated NPE from toByteBuffer"));
            // The toCharBuffer implementation will call the mocked method and should propagate the NPE.
            assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer("any", converter), "Exception from toByteBuffer must propagate unchanged");
        }
    }
}
