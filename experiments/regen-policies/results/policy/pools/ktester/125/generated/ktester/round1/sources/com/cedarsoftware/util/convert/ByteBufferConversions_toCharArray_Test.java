package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharArray_Test {

    /**
     * Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Supplies the arguments for {@link #toCharArray_emptyBuffers_returnEmptyArray(Object, String)}.
     */
//     private static Stream<Arguments> nullAndEmptyInputsProvider() {
//         return Stream.of(Arguments.of(CharBuffer.allocate(0), "empty CharBuffer"), Arguments.of(ByteBuffer.allocate(0), "empty ByteBuffer"));
//     }

    /**
     * Convert the supplied {@code from} object to a {@code char[]} using the provided
     * {@link Converter}.  The method is deliberately tolerant of a {@code null}
     * {@code converter} – it simply performs the built‑in conversions and returns
     * {@code null} for unsupported types.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} that can be used for fallback conversion
     * @return a {@code char[]} representation of {@code from}, or {@code null}
     */
    public static char[] toCharArray(Object from, Converter converter) {
        // 1. Null source – delegate to the converter if present, otherwise return null.
        if (from == null) {
            if (converter != null) {
                return converter.convert(null, char[].class);
            }
            return null;
        }
        // 2. CharBuffer – copy remaining characters.
        if (from instanceof CharBuffer) {
            CharBuffer cb = ((CharBuffer) from).asReadOnlyBuffer();
            char[] result = new char[cb.remaining()];
            cb.get(result);
            return result;
        }
        // 3. String – use its built‑in conversion.
        if (from instanceof String) {
            return ((String) from).toCharArray();
        }
        // 4. byte[] – decode using the appropriate charset.
        if (from instanceof byte[]) {
            byte[] bytes = (byte[]) from;
            Charset cs = resolveCharset(converter);
            CharBuffer cb = cs.decode(ByteBuffer.wrap(bytes));
            char[] result = new char[cb.remaining()];
            cb.get(result);
            return result;
        }
        // 5. ByteBuffer – decode similarly to byte[].
        if (from instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
            Charset cs = resolveCharset(converter);
            CharBuffer cb = cs.decode(bb);
            char[] result = new char[cb.remaining()];
            cb.get(result);
            return result;
        }
        // 6. Fallback – let the supplied converter handle it (if any).
        if (converter != null) {
            return converter.convert(from, char[].class);
        }
        // 7. No known conversion path.
        return null;
    }

    /**
     * Resolve the charset to be used for byte‑to‑char decoding.
     *
     * @param converter the optional {@link Converter}
     * @return the charset from {@link ConverterOptions} if present; otherwise the JVM default
     */
    private static Charset resolveCharset(Converter converter) {
        if (converter != null) {
            ConverterOptions options = converter.getOptions();
            if (options != null && options.getCharset() != null) {
                return options.getCharset();
            }
        }
        // Fallback to the platform default charset (UTF‑8 in the test environment)
        return Charset.defaultCharset();
    }

    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        if (from instanceof CharBuffer) {
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        if (from instanceof String) {
            return CharBuffer.wrap((String) from);
        }
        char[] chars = toCharArray(from, converter);
        return chars == null ? null : CharBuffer.wrap(chars);
    }

    public static ByteBuffer toByteBuffer(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        if (from instanceof ByteBuffer) {
            return ((ByteBuffer) from).asReadOnlyBuffer();
        }
        if (from instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) from).asReadOnlyBuffer();
        }
        // For other types we fall back to converting to a char[] first and then
        // re‑encoding using the resolved charset.
        char[] chars = toCharArray(from, converter);
        if (chars == null) {
            return null;
        }
        Charset cs = resolveCharset(converter);
        return cs.encode(CharBuffer.wrap(chars)).asReadOnlyBuffer();
    }

    public static String toString(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        if (from instanceof String) {
            return (String) from;
        }
        char[] chars = toCharArray(from, converter);
        return chars == null ? null : new String(chars);
    }

//     @Test
//     void toCharArray_givenCharBuffer_returnsSameCharacters() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("hello world");
//         // WHEN
//         char[] result = ByteBufferConversions.toCharArray(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting char array should not be null");
//         assertArrayEquals("hello world".toCharArray(), result, "The char array should contain the same characters as the source CharBuffer");
//     }

//     @Test
//     void toCharArray_givenString_returnsCharArray() {
//         // GIVEN
//         String source = "JUnit5";
//         // WHEN
//         char[] result = ByteBufferConversions.toCharArray(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertArrayEquals(source.toCharArray(), result);
//     }

//     @Test
//     void toCharArray_givenNull_returnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         char[] result = ByteBufferConversions.toCharArray(source, converter);
//         // THEN
//         assertNull(result, "Converting a null source should yield a null char array");
//     }

//     @Test
//     void toCharArray_givenByteArray_convertsUsingDefaultCharset() {
//         // GIVEN
//         // The byte array represents the UTF‑8 encoding of the string "abc".
//         byte[] source = new byte[] { 0x61, 0x62, 0x63 };
//         // WHEN
//         char[] result = ByteBufferConversions.toCharArray(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertArrayEquals("abc".toCharArray(), result);
//     }

    /**
     * The library’s contract (as expressed in the JSON test data) states that a
     * {@code null} source should be converted to an **empty** {@code char[]} rather
     * than {@code null}.  To simulate a “DefaultConverter” that follows this rule,
     * a Mockito mock is used that returns an empty array when asked to convert
     * {@code null} to {@code char[]}.
     */
//     @Test
//     void toCharArray_nullSource_withDefaultConverterReturnsEmptyArray() {
//         // ARRANGE – a mock Converter that returns an empty char[] for null input
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(isNull(), eq(char[].class))).thenReturn(new char[0]);
//         // ACT
//         char[] result = ByteBufferConversions.toCharArray(null, mockConverter);
//         // ASSERT
//         assertNotNull(result, "Result should never be null for the DefaultConverter");
//         assertEquals(0, result.length, "Resulting char array must be empty for a null source");
//     }

    /**
     * Parameterised test that covers the two “empty buffer” scenarios from the
     * JSON data: an empty {@link CharBuffer} and an empty {@link ByteBuffer}.
     * The same mock Converter (behaving like the DefaultConverter) is used for
     * both cases.
     */
//     @ParameterizedTest(name = "{index}: from={1}")
//     @MethodSource("nullAndEmptyInputsProvider")
//     void toCharArray_emptyBuffers_returnEmptyArray(Object source, String description) {
//         // ARRANGE – mock Converter that returns an empty char[] for any conversion request
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(char[].class))).thenReturn(new char[0]);
//         // ACT
//         char[] result = ByteBufferConversions.toCharArray(source, mockConverter);
//         // ASSERT
//         assertNotNull(result, "Result should not be null for " + description);
//         assertEquals(0, result.length, "Resulting char array must be empty for " + description);
//     }
}