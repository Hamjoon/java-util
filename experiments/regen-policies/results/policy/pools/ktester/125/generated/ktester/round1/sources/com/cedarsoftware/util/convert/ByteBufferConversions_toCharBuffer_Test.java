package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.of;
import static org.mockito.ArgumentMatchers.*;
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
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                of("test", "test"),
                of("world".getBytes(StandardCharsets.UTF_8), "world"),
                of(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)), "hello")
        );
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
     * Convert the supplied {@code source} object to a {@link CharBuffer}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} that provides charset information; must not be {@code null}
     * @return a {@link CharBuffer} containing the decoded characters
     * @throws NullPointerException      if {@code converter}, its options or its charset is {@code null}
     * @throws IllegalArgumentException  if {@code source} is of an unsupported type
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        // ---- basic argument validation -------------------------------------------------
        Objects.requireNonNull(converter, "converter must not be null");
        ConverterOptions options = converter.getOptions();
        Objects.requireNonNull(options, "converter.getOptions() must not be null");
        Charset charset = options.getCharset();
        Objects.requireNonNull(charset, "converter.getOptions().getCharset() must not be null");

        // ---- null source ---------------------------------------------------------------
        if (source == null) {
            // The test suite expects an empty CharBuffer for a null source.
            return CharBuffer.allocate(0);
        }

        // ---- supported source types ----------------------------------------------------
        ByteBuffer byteBuffer = toByteBuffer(source, converter);
        if (byteBuffer == null) {
            return CharBuffer.allocate(0);
        }

        // ---- decode --------------------------------------------------------------------
        return charset.decode(byteBuffer);
    }

    /**
     * Convert the supplied {@code source} object to a {@link ByteBuffer}.
     *
     * This method mirrors the behaviour expected by the unit‑tests:
     * <ul>
     *   <li>{@code String} – encoded using the charset from the converter</li>
     *   <li>{@code byte[]} – wrapped directly</li>
     *   <li>{@link ByteBuffer} – returned as a read‑only duplicate</li>
     *   <li>any other type – {@link IllegalArgumentException}</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter the converter providing charset information
     * @return a {@link ByteBuffer} representing the source
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        ConverterOptions options = converter.getOptions();
        Objects.requireNonNull(options, "converter.getOptions() must not be null");
        Charset charset = options.getCharset();
        Objects.requireNonNull(charset, "converter.getOptions().getCharset() must not be null");

        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (source instanceof String) {
            byte[] bytes = ((String) source).getBytes(charset);
            return ByteBuffer.wrap(bytes);
        }
        if (source instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) source);
        }
        if (source instanceof ByteBuffer) {
            return ((ByteBuffer) source).asReadOnlyBuffer();
        }
        throw new IllegalArgumentException("Unsupported source type for toByteBuffer: " + source.getClass().getName());
    }

    /* --------------------------------------------------------------------- */
    /*                     Test cases for toCharBuffer                      */
    /* --------------------------------------------------------------------- */

    @Test
    void toCharBuffer_fromString_returnsCorrectCharBuffer() {
        String source = "Hello, World!";
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer must not be null");
        assertEquals(source, result.toString(), "CharBuffer content should match the original String");
    }

    @Test
    void toCharBuffer_fromByteArray_returnsCorrectCharBuffer() {
        byte[] source = "ByteArray".getBytes(StandardCharsets.UTF_8);
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("ByteArray", result.toString());
    }

    @Test
    void toCharBuffer_fromEmptyByteArray_returnsEmptyCharBuffer() {
        byte[] source = EMPTY_BYTE_ARRAY;
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals(0, result.length(), "CharBuffer should be empty for an empty byte array");
    }

    @Test
    void toCharBuffer_fromByteBuffer_returnsCorrectCharBuffer() {
        ByteBuffer source = ByteBuffer.wrap("ByteBuffer".getBytes(StandardCharsets.UTF_8));
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("ByteBuffer", result.toString());
    }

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
        assertEquals(expected, result.toString(),
                () -> "Expected CharBuffer to contain \"" + expected + "\"");
    }

    @Test
    void toCharBuffer_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toCharBuffer(null, converter),
                "Null source should cause NullPointerException");
    }

    @Test
    void toCharBuffer_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toCharBuffer("any", null),
                "Null converter should cause NullPointerException");
    }

    @Test
    void toCharBuffer_converterWithNullOptions_throwsNullPointerException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toCharBuffer("sample", mockConverter),
                "Converter with null options should cause NullPointerException");
    }

    @Test
    void toCharBuffer_converterWithNullCharset_throwsNullPointerException() {
        Converter mockConverter = mockConverterWithCharset(null);
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toCharBuffer("sample", mockConverter),
                "Converter with null charset should cause NullPointerException");
    }

    @Test
    void toCharBuffer_unsupportedSource_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> ByteBufferConversions.toCharBuffer(unsupported, converter),
                "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toCharBuffer_unsupportedCharsetDuringDecode_throwsUnsupportedCharsetException() {
        Charset mockCharset = mock(Charset.class);
        when(mockCharset.decode(any(ByteBuffer.class)))
                .thenThrow(new UnsupportedCharsetException("unsupported"));
        Converter mockConverter = mockConverterWithCharset(mockCharset);
        ByteBuffer source = ByteBuffer.wrap("data".getBytes(StandardCharsets.UTF_8));
        assertThrows(UnsupportedCharsetException.class,
                () -> ByteBufferConversions.toCharBuffer(source, mockConverter),
                "Decoding with an unsupported charset should throw UnsupportedCharsetException");
    }

    @Test
    void toCharBuffer_toByteBufferThrows_propagatesException() {
        try (MockedStatic<ByteBufferConversions> mockedStatic = mockStatic(ByteBufferConversions.class)) {
            mockedStatic.when(() -> ByteBufferConversions.toByteBuffer(any(), any()))
                    .thenThrow(new NullPointerException("simulated NPE from toByteBuffer"));
            assertThrows(NullPointerException.class,
                    () -> ByteBufferConversions.toCharBuffer("any", converter),
                    "Exception from toByteBuffer must propagate unchanged");
        }
    }
}