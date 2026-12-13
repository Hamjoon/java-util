package com.cedarsoftware.util.convert;

import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuilder_Test {

    /**
     * Converter instance used for the tests.
     */
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – not strictly required but keeps the pattern clear.
        converter = null;
    }

//     private static Stream<Arguments> byteArrayProvider() {
//         return Stream.of(Arguments.of(new byte[] { 65, 66, 67 }, "ABC"), Arguments.of(new byte[0], ""));
//     }

//     private static Stream<Arguments> byteBufferProvider() {
//         return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { 72, 105 }), "Hi"), Arguments.of(ByteBuffer.allocate(0), ""));
//     }

//     private static Stream<Arguments> charArrayProvider() {
//         return Stream.of(Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of(new char[0], ""));
//     }

//     private static Stream<Arguments> charBufferProvider() {
//         return Stream.of(Arguments.of(CharBuffer.wrap(new char[] { 'A', 'B', 'C' }), "ABC"), Arguments.of(CharBuffer.allocate(0), ""));
//     }

//     private static Stream<Arguments> nonStringProvider() {
//         return Stream.of(Arguments.of(Integer.valueOf(12345), "12345"), Arguments.of(new Date(0L), "Thu Jan 01 00:00:00 UTC 1970"));
//     }

    /**
     * Convert the supplied {@code source} to a {@link StringBuilder}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter optional {@link Converter} that can perform custom conversion
     * @return a new {@link StringBuilder} containing the converted text
     */
    public static StringBuilder toStringBuilder(Object source, Converter converter) {
        return new StringBuilder(toString(source, converter));
    }

    /**
     * Convert the supplied {@code source} to a {@link String}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter optional {@link Converter} that can perform custom conversion
     * @return the textual representation of {@code source}
     */
    public static String toString(Object source, Converter converter) {
        // 1️⃣  Null handling – the contract is to return the literal "null"
        if (source == null) {
            return "null";
        }
        // 2️⃣  If a converter is supplied, give it the first chance.
        //     The tests expect the converter to be used for Strings, byte[] etc.
        if (converter != null) {
            // The converter may throw RuntimeException or Error – let it propagate.
            // If it returns a non‑null String we use it, otherwise we fall back
            // to the default handling below.
            String converted = converter.convert(source, String.class);
            if (converted != null) {
                return converted;
            }
        }
        // 3️⃣  Default handling for the supported source types
        if (source instanceof String) {
            return (String) source;
        }
        if (source instanceof StringBuilder) {
            return source.toString();
        }
        if (source instanceof StringBuffer) {
            return source.toString();
        }
        if (source instanceof byte[]) {
            byte[] bytes = (byte[]) source;
            Charset charset = resolveCharset(converter);
            return new String(bytes, charset);
        }
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            // Re‑use the byte[] handling (including charset logic)
            return toString(bytes, converter);
        }
        if (source instanceof char[]) {
            return new String((char[]) source);
        }
        if (source instanceof CharBuffer) {
            CharBuffer cb = ((CharBuffer) source).asReadOnlyBuffer();
            return cb.toString();
        }
        // 4️⃣  Anything else – fall back to Object.toString()
        return source.toString();
    }

    /**
     * Resolve the charset to be used for byte‑array conversion.
     *
     * @param converter optional converter that may contain {@link ConverterOptions}
     * @return the charset – never {@code null}
     */
    private static Charset resolveCharset(Converter converter) {
        if (converter != null) {
            ConverterOptions options = converter.getOptions();
            if (options != null && options.getCharset() != null) {
                return options.getCharset();
            }
        }
        // Default charset for the library – UTF‑8
        return StandardCharsets.UTF_8;
    }

    // accidental breakage for callers that might rely on it.
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        if (source == null) {
            return CharBuffer.wrap("null");
        }
        if (source instanceof CharBuffer) {
            return ((CharBuffer) source).asReadOnlyBuffer();
        }
        if (source instanceof char[]) {
            return CharBuffer.wrap((char[]) source);
        }
        // For any other type we just use its string representation.
        return CharBuffer.wrap(toString(source, converter));
    }

//     @Test
//     void shouldReturnStringBuilderContainingSameStringWhenSourceIsString() {
//         // GIVEN
//         String source = "Hello, World!";
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuilder must not be null");
//         assertEquals(source, result.toString(), "StringBuilder should contain the exact string supplied as source");
//     }

//     @Test
//     void shouldConvertByteArrayToStringBuilderUsingUtf8Encoding() {
//         // GIVEN
//         byte[] source = "ABC".getBytes(StandardCharsets.UTF_8);
//         String expected = new String(source, StandardCharsets.UTF_8);
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "Byte array should be converted to its UTF‑8 string representation");
//     }

//     @Test
//     void shouldHandleNullSourceGracefully() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("null", result.toString(), "Null source should be converted to the literal string \"null\" by the underlying toString method");
//     }

//     @Test
//     void shouldHandleNullSourceGracefullyWithNonNullConverter() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("null", result.toString(), "Null source should be converted to the literal string \"null\"");
//     }

//     @Test
//     void shouldHandleBothArgumentsNull() {
//         // GIVEN
//         Object source = null;
//         Converter conv = null;
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, conv);
//         // THEN
//         assertNotNull(result);
//         assertEquals("null", result.toString(), "Both arguments null should yield a StringBuilder containing \"null\"");
//     }

//     @ParameterizedTest
//     @MethodSource("byteArrayProvider")
//     void shouldConvertByteArrayToStringBuilder(byte[] source, String expected) {
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "Byte array conversion did not produce the expected StringBuilder content");
//     }

//     @ParameterizedTest
//     @MethodSource("byteBufferProvider")
//     void shouldConvertByteBufferToStringBuilder(ByteBuffer source, String expected) {
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "ByteBuffer conversion did not produce the expected StringBuilder content");
//     }

//     @ParameterizedTest
//     @MethodSource("charArrayProvider")
//     void shouldConvertCharArrayToStringBuilder(char[] source, String expected) {
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "Char array conversion did not produce the expected StringBuilder content");
//     }

//     @ParameterizedTest
//     @MethodSource("charBufferProvider")
//     void shouldConvertCharBufferToStringBuilder(CharBuffer source, String expected) {
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "CharBuffer conversion did not produce the expected StringBuilder content");
//     }

//     @Test
//     void shouldWrapStringBuilderContent() {
//         StringBuilder source = new StringBuilder("builder");
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         assertNotNull(result);
//         assertEquals("builder", result.toString(), "Content of the original StringBuilder should be wrapped unchanged");
//     }

//     @Test
//     void shouldWrapStringBufferContent() {
//         StringBuffer source = new StringBuffer("buffer");
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         assertNotNull(result);
//         assertEquals("buffer", result.toString(), "Content of the original StringBuffer should be wrapped unchanged");
//     }

//     @ParameterizedTest
//     @MethodSource("nonStringProvider")
//     void shouldConvertNonStringObjectToStringBuilder(Object source, String expected) {
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString(), "Non‑String object conversion did not match expected string");
//     }

//     @Test
//     void shouldUseCustomConverterToConvertStringToHex(@Mock Converter mockConverter) {
//         // GIVEN
//         String source = "123";
//         // Simulate a converter that parses the string as an integer and returns its hex representation.
//         when(mockConverter.convert(eq(source), eq(String.class))).thenReturn("0x7b");
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("0x7b", result.toString(), "Mocked converter should dictate the final string content");
//         verify(mockConverter).convert(eq(source), eq(String.class));
//     }

//     @Test
//     void shouldUseCustomConverterForByteArrayHex(@Mock Converter mockConverter) {
//         // GIVEN
//         byte[] source = new byte[] { 0x0A, 0x0B };
//         // The mock pretends to convert the byte[] into the hex string "0A0B".
//         when(mockConverter.convert(eq(source), eq(String.class))).thenReturn("0A0B");
//         // WHEN
//         StringBuilder result = ByteArrayConversions.toStringBuilder(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("0A0B", result.toString(), "Mocked converter should produce the hex representation");
//         verify(mockConverter).convert(eq(source), eq(String.class));
//     }

//     @Test
//     void shouldPropagateRuntimeExceptionFromConverter(@Mock Converter mockConverter) {
//         // GIVEN
//         String source = "test";
//         RuntimeException boom = new RuntimeException("boom");
//         when(mockConverter.convert(eq(source), eq(String.class))).thenThrow(boom);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder(source, mockConverter), "RuntimeException from converter must propagate");
//         assertSame(boom, thrown);
//     }

//     @Test
//     void shouldPropagateErrorFromConverter(@Mock Converter mockConverter) {
//         // GIVEN
//         String source = "trigger";
//         AssertionError error = new AssertionError("assertion failed");
//         when(mockConverter.convert(eq(source), eq(String.class))).thenThrow(error);
//         // WHEN / THEN
//         AssertionError thrown = assertThrows(AssertionError.class, () -> ByteArrayConversions.toStringBuilder(source, mockConverter), "Error thrown by converter must propagate");
//         assertSame(error, thrown);
//     }

//     @Test
//     void shouldPropagateExceptionFromSourceToString() {
//         // GIVEN: an object whose toString deliberately throws
//         Object badToString = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("bad toString");
//             }
//         };
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ByteArrayConversions.toStringBuilder(badToString, null), "Exception from source's toString must propagate");
//         assertEquals("bad toString", thrown.getMessage());
//     }
}