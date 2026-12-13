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
import org.mockito.Mock;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharBuffer_Test {

    // the Converter used in every test
    private Converter converter;

    /**
     * 1. Null and Invalid Arguments **
     */
    @Nested
    class NullAndInvalidArguments {

        @Test
        void toCharBuffer_nullSource_throwsNullPointerException() {
            // GIVEN
            Object source = null;
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, converter), "Passing a null source should throw NullPointerException");
        }

        @Test
        void toCharBuffer_nullConverter_throwsNullPointerException() {
            // GIVEN
            String source = "someString";
            Converter nullConverter = null;
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, nullConverter), "Passing a null Converter should throw NullPointerException");
        }
    }

    /**
     * 2. Converter Options Null Cases **
     */
    @Nested
    class ConverterOptionsNullCases {

        /**
         * Helper that creates a Converter mock whose {@code getOptions()} returns {@code null}.
         */
        private Converter mockConverterWithNullOptions() {
            Converter mock = mock(Converter.class);
            when(mock.getOptions()).thenReturn(null);
            return mock;
        }

        /**
         * Helper that creates a Converter mock whose {@code getOptions().getCharset()} returns {@code null}.
         */
        private Converter mockConverterWithNullCharset() {
            ConverterOptions mockOptions = mock(ConverterOptions.class);
            when(mockOptions.getCharset()).thenReturn(null);
            Converter mock = mock(Converter.class);
            when(mock.getOptions()).thenReturn(mockOptions);
            return mock;
        }

        @Test
        void toCharBuffer_converterWithNullOptions_throwsNullPointerException() {
            // GIVEN
            String source = "someString";
            Converter mockConverter = mockConverterWithNullOptions();
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter), "Converter returning null options should cause NPE");
        }

        @Test
        void toCharBuffer_converterWithNullCharset_throwsNullPointerException() {
            // GIVEN
            String source = "someString";
            Converter mockConverter = mockConverterWithNullCharset();
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharBuffer(source, mockConverter), "Converter with options that return null charset should cause NPE");
        }
    }

    /**
     * 3. Unsupported Source Types **
     */
    @Nested
    class UnsupportedSourceTypes {

        @Test
        void toCharBuffer_unsupportedSource_throwsIllegalArgumentException() {
            // GIVEN
            // Integer is not a supported source type
            Integer unsupported = 12345;
            // WHEN / THEN
            assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharBuffer(unsupported, converter), "Unsupported source type should trigger IllegalArgumentException");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default Converter – it defaults to UTF‑8 charset.
        converter = createDefaultConverter();
    }

    /**
     * Supplies the combinations described in the JSON file.
     */
    private static Stream<Arguments> invalidArgumentProvider() {
        // Mock converters for the special cases
        // default (UTF‑8)
        Converter validConverter = createDefaultConverter();
        // Converter with null options
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter with null charset
        ConverterOptions optsWithNullCharset = mock(ConverterOptions.class);
        when(optsWithNullCharset.getCharset()).thenReturn(null);
        Converter converterWithNullCharset = mock(Converter.class);
        when(converterWithNullCharset.getOptions()).thenReturn(optsWithNullCharset);
        return Stream.of(// Null source
        Arguments.of(null, validConverter, NullPointerException.class), // Null converter
        Arguments.of("someString", null, NullPointerException.class), // Converter with null options
        Arguments.of("someString", converterWithNullOptions, NullPointerException.class), // Converter with null charset
        Arguments.of("someString", converterWithNullCharset, NullPointerException.class), // Unsupported source type
        Arguments.of(12345, validConverter, IllegalArgumentException.class));
    }

    /**
     * Helper that creates a {@link Converter} with default options (UTF‑8 charset).
     */
//     private static Converter createDefaultConverter() {
//         // The no‑arg constructor uses the library's default options (UTF‑8).
//         return new Converter();
//     }

    @Test
    void toCharBuffer_convertsByteArrayToCharBuffer() {
        // GIVEN
        String source = "Hello ByteArray!";
        byte[] bytes = source.getBytes(StandardCharsets.UTF_8);
        // WHEN
        CharBuffer result = ByteBufferConversions.toCharBuffer(bytes, converter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer must not be null");
        assertEquals(source, result.toString(), "CharBuffer should contain the original string");
    }

    @Test
    void toCharBuffer_convertsByteBufferToCharBuffer() {
        // GIVEN
        String source = "ByteBuffer → CharBuffer";
        ByteBuffer byteBuf = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));
        // WHEN
        CharBuffer result = ByteBufferConversions.toCharBuffer(byteBuf, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result.toString(), "Conversion from ByteBuffer should preserve characters");
    }

    @Test
    void toCharBuffer_convertsStringToCharBuffer() {
        // GIVEN
        String source = "String input";
        // WHEN
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result.toString(), "String should be encoded using the converter's charset and decoded back");
    }

    @Test
    void toCharBuffer_handlesEmptyInput() {
        // GIVEN
        byte[] empty = new byte[0];
        // WHEN
        CharBuffer result = ByteBufferConversions.toCharBuffer(empty, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.length(), "Empty byte array must result in an empty CharBuffer");
    }

    @Test
    void toCharBuffer_returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, converter);
        // THEN
        // The conversion contract of Converter returns null for object types,
        // which propagates to an empty CharBuffer (decode of an empty buffer).
        // The implementation of ByteBufferConversions returns a non‑null CharBuffer,
        // but its length should be zero.
        assertNotNull(result, "Result should be a non‑null CharBuffer");
        assertEquals(0, result.length(), "Null source should produce an empty CharBuffer");
    }

    /* -------------------------------------------------------------
     *  Parameterized version of the negative cases (optional – shows
     *  how the same logic can be expressed with a single test method).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => from={0}, converterDesc={1}, expected={2}")
    @MethodSource("invalidArgumentProvider")
    void toCharBuffer_invalidArguments(Object from, Converter converterArg, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ByteBufferConversions.toCharBuffer(from, converterArg));
    }
}