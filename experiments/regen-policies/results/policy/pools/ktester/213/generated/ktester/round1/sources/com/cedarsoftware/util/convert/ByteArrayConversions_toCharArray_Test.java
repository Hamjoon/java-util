package com.cedarsoftware.util.convert;

import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharArray_Test {

    private Converter converter;

    // used when we do not need special behaviour
    private Converter defaultConverter;

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

//     private static Stream<Arguments> standardConversionProvider() {
//         return // plain String
//         Stream.// plain String
//         of(// char[]
//         Arguments.of("Hello World", "Hello World"), // StringBuilder
//         Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, "Java"), // StringBuffer
//         Arguments.of(new StringBuilder("Builder"), "Builder"), Arguments.of(new StringBuffer("Buffer"), "Buffer"));
//     }

//     private static Stream<Arguments> emptyAndWhitespaceProvider() {
//         return Stream.of(Arguments.of("", ""), Arguments.of("   \t\n", "   \t\n"));
//     }

//     private static Stream<Arguments> unicodeProvider() {
//         return // Musical symbol G clef (U+1D11E) – represented by a surrogate pair in UTF‑16
//         Stream.// Musical symbol G clef (U+1D11E) – represented by a surrogate pair in UTF‑16
//         of(// Musical symbol G clef (U+1D11E) – represented by a surrogate pair in UTF‑16
//         Arguments.of("café", "café"), // Grinning face emoji (U+1F600)
//         Arguments.of("\uD834\uDD1Emusical", "\uD834\uDD1Emusical"), Arguments.of("\uD83D\uDE00 smile", "\uD83D\uDE00 smile"));
//     }

    /**
     * Convert the supplied {@code source} to a {@code char[]} using the supplied {@code converter}
     * when it is non‑null.  When {@code converter} is {@code null} a built‑in conversion is used.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can turn {@code source} into a {@link String},
     *                  or {@code null} to use the default conversion logic
     * @return a character array representing the source
     * @throws NullPointerException if {@code source} is {@code null} or if a non‑null
     *                               converter returns {@code null}
     */
    public static char[] toCharArray(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // 1️⃣  If a converter is supplied, delegate to it first.
        if (converter != null) {
            // The contract of Converter is to return a String representation.
            String converted = converter.convert(source, String.class);
            if (converted == null) {
                throw new NullPointerException("Converter returned null");
            }
            return converted.toCharArray();
        }
        // 2️⃣  No converter – use the built‑in handling.
        if (source instanceof char[]) {
            // Already a char array – safe to cast.
            return (char[]) source;
        }
        if (source instanceof byte[]) {
            // Decode the byte array using UTF‑8 (the default charset for the library).
            Charset charset = StandardCharsets.UTF_8;
            return new String((byte[]) source, charset).toCharArray();
        }
        if (source instanceof String) {
            return ((String) source).toCharArray();
        }
        if (source instanceof StringBuilder) {
            return source.toString().toCharArray();
        }
        if (source instanceof StringBuffer) {
            return source.toString().toCharArray();
        }
        // 3️⃣  Fallback – use the object's {@code toString()} representation.
        // This path is reached for types like Number when no converter is supplied.
        String fallback = source.toString();
        return fallback != null ? fallback.toCharArray() : new char[0];
    }

    // for completeness but simply delegates to the char[] implementation.
    public static java.nio.CharBuffer toCharBuffer(Object source, Converter converter) {
        return java.nio.CharBuffer.wrap(toCharArray(source, converter));
    }

//     @Test
//     void toCharArray_givenString_returnsCorrectCharArray() {
//         // GIVEN
//         String source = "hello";
//         // WHEN
//         char[] result = ByteArrayConversions.toCharArray(source, converter);
//         // THEN
//         assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o' }, result);
//     }

//     @Test
//     void toCharArray_givenByteArray_returnsCorrectCharArray() {
//         // GIVEN
//         byte[] source = "world".getBytes(StandardCharsets.UTF_8);
//         // WHEN
//         char[] result = ByteArrayConversions.toCharArray(source, converter);
//         // THEN
//         assertArrayEquals(new char[] { 'w', 'o', 'r', 'l', 'd' }, result);
//     }

//     @Test
//     void toCharArray_givenNull_throwsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(source, converter));
//     }

    /* --------------------------------------------------------------
     *  1.  Null handling
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_givenNullSourceAndNullConverter_throwsNullPointerException() {
//         // Both arguments are null – the delegated toString cannot handle this.
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, null));
//     }

//     @Test
//     void toCharArray_givenNullSourceAndNonNullConverter_throwsNullPointerException() {
//         // The source is null but a Converter instance is supplied.
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, defaultConverter));
//     }

    /* --------------------------------------------------------------
     *  2.  Standard conversions (String, char[], StringBuilder, StringBuffer)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0}")
//     @MethodSource("standardConversionProvider")
//     void toCharArray_standardConversions(Object source, String expected) {
//         char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
//         assertArrayEquals(expected.toCharArray(), result);
//     }

    /* --------------------------------------------------------------
     *  3.  Empty and whitespace strings
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: source=\"{0}\"")
//     @MethodSource("emptyAndWhitespaceProvider")
//     void toCharArray_emptyAndWhitespace(String source, String expected) {
//         char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
//         assertArrayEquals(expected.toCharArray(), result);
//     }

    /* --------------------------------------------------------------
     *  4.  Unicode handling
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: source=\"{0}\"")
//     @MethodSource("unicodeProvider")
//     void toCharArray_unicodeStrings(String source, String expected) {
//         char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
//         assertArrayEquals(expected.toCharArray(), result);
//     }

    /* --------------------------------------------------------------
     *  5.  Custom converter behaviour – mock a Converter to return a
     *      specific String (hex representation, Base64, etc.)
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_customNumberToHexConverter() {
//         // Arrange – a mock Converter that pretends to turn any Number into a hex string
//         Converter hexConverter = mock(Converter.class);
//         when(hexConverter.convert(eq(12345), eq(String.class))).thenReturn("303132333435");
//         // Act
//         char[] result = ByteArrayConversions.toCharArray(12345, hexConverter);
//         // Assert
//         assertArrayEquals("303132333435".toCharArray(), result);
//         verify(hexConverter).convert(eq(12345), eq(String.class));
//     }

//     @Test
//     void toCharArray_customByteArrayBase64Converter() {
//         // Arrange – a mock Converter that pretends to Base64‑encode a byte[]
//         // "ABC"
//         byte[] source = new byte[] { 0x41, 0x42, 0x43 };
//         Converter base64Converter = mock(Converter.class);
//         when(base64Converter.convert(eq(source), eq(String.class))).thenReturn("QUJD");
//         // Act
//         char[] result = ByteArrayConversions.toCharArray(source, base64Converter);
//         // Assert
//         assertArrayEquals("QUJD".toCharArray(), result);
//         verify(base64Converter).convert(eq(source), eq(String.class));
//     }

    /* --------------------------------------------------------------
     *  6.  Null‑returning converter – should lead to NPE when the
     *      returned String is null.
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_nullReturningConverter_throwsNullPointerException() {
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), eq(String.class))).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray("any", nullReturning));
//     }

    /* --------------------------------------------------------------
     *  9.  Unchecked exception propagation (RuntimeException)
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_converterThrowsRuntimeException_propagates() {
//         Converter runtimeThrower = mock(Converter.class);
//         when(runtimeThrower.convert(any(), eq(String.class))).thenThrow(new RuntimeException("unchecked"));
//         assertThrows(RuntimeException.class, () -> ByteArrayConversions.toCharArray("test", runtimeThrower));
//     }

    /* --------------------------------------------------------------
     * 10.  Null converter with a non‑null source – should fall back to
     *     default conversion logic (behaviour already covered by the
     *     standard conversion tests, but we keep an explicit test).
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_nullConverterFallsBackToDefault() {
//         char[] result = ByteArrayConversions.toCharArray("fallback", null);
//         assertArrayEquals("fallback".toCharArray(), result);
//     }
}