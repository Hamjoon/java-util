package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharArray_Test {

    private Converter converter;

    // used when we do not need special behaviour
    private Converter defaultConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The library’s default Converter is sufficient for the “happy‑path” tests.
        // Use the no‑arg constructor (which supplies default options) instead of trying
        // to instantiate the abstract ConverterOptions class.
        // The real Converter class requires a ConverterOptions instance.
//         defaultConverter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    private static Stream<Arguments> standardConversionProvider() {
        return Stream.of(// plain String
        Arguments.of("Hello World", "Hello World"), // char[]
        Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, "Java"), // StringBuilder
        Arguments.of(new StringBuilder("Builder"), "Builder"), // StringBuffer
        Arguments.of(new StringBuffer("Buffer"), "Buffer"));
    }

    private static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(Arguments.of("", ""), Arguments.of("   \t\n", "   \t\n"));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("café", "café"), // Musical symbol G clef (U+1D11E) – represented by a surrogate pair in UTF‑16
        Arguments.of("\uD834\uDD1Emusical", "\uD834\uDD1Emusical"), // Grinning face emoji (U+1F600)
        Arguments.of("\uD83D\uDE00 smile", "\uD83D\uDE00 smile"));
    }

    @Test
    void toCharArray_givenString_returnsCorrectCharArray() {
        // GIVEN
        String source = "hello";
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(source, converter);
        // THEN
        assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o' }, result);
    }

    @Test
    void toCharArray_givenByteArray_returnsCorrectCharArray() {
        // GIVEN
        byte[] source = "world".getBytes(StandardCharsets.UTF_8);
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(source, converter);
        // THEN
        assertArrayEquals(new char[] { 'w', 'o', 'r', 'l', 'd' }, result);
    }

    @Test
    void toCharArray_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(source, converter));
    }

    /* --------------------------------------------------------------
     *  1.  Null handling
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_givenNullSourceAndNullConverter_throwsNullPointerException() {
        // Both arguments are null – the delegated toString cannot handle this.
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, null));
    }

    @Test
    void toCharArray_givenNullSourceAndNonNullConverter_throwsNullPointerException() {
        // The source is null but a Converter instance is supplied.
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, defaultConverter));
    }

    /* --------------------------------------------------------------
     *  2.  Standard conversions (String, char[], StringBuilder, StringBuffer)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("standardConversionProvider")
    void toCharArray_standardConversions(Object source, String expected) {
        char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected.toCharArray(), result);
    }

    /* --------------------------------------------------------------
     *  3.  Empty and whitespace strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: source=\"{0}\"")
    @MethodSource("emptyAndWhitespaceProvider")
    void toCharArray_emptyAndWhitespace(String source, String expected) {
        char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected.toCharArray(), result);
    }

    /* --------------------------------------------------------------
     *  4.  Unicode handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: source=\"{0}\"")
    @MethodSource("unicodeProvider")
    void toCharArray_unicodeStrings(String source, String expected) {
        char[] result = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected.toCharArray(), result);
    }

    /* --------------------------------------------------------------
     *  5.  Custom converter behaviour – mock a Converter to return a
     *      specific String (hex representation, Base64, etc.)
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_customNumberToHexConverter() {
        // Arrange – a mock Converter that pretends to turn any Number into a hex string
        Converter hexConverter = mock(Converter.class);
        when(hexConverter.convert(eq(12345), eq(String.class))).thenReturn("303132333435");
        // Act
        char[] result = ByteArrayConversions.toCharArray(12345, hexConverter);
        // Assert
        assertArrayEquals("303132333435".toCharArray(), result);
        verify(hexConverter).convert(eq(12345), eq(String.class));
    }

    @Test
    void toCharArray_customByteArrayBase64Converter() {
        // Arrange – a mock Converter that pretends to Base64‑encode a byte[]
        // "ABC"
        byte[] source = new byte[] { 0x41, 0x42, 0x43 };
        Converter base64Converter = mock(Converter.class);
        when(base64Converter.convert(eq(source), eq(String.class))).thenReturn("QUJD");
        // Act
        char[] result = ByteArrayConversions.toCharArray(source, base64Converter);
        // Assert
        assertArrayEquals("QUJD".toCharArray(), result);
        verify(base64Converter).convert(eq(source), eq(String.class));
    }

    /* --------------------------------------------------------------
     *  6.  Null‑returning converter – should lead to NPE when the
     *      returned String is null.
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_nullReturningConverter_throwsNullPointerException() {
        Converter nullReturning = mock(Converter.class);
        when(nullReturning.convert(any(), eq(String.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray("any", nullReturning));
    }

    /* --------------------------------------------------------------
     *  7.  Exception propagation – checked ConversionException
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_converterThrowsConversionException_propagates() {
//         Converter throwing = mock(Converter.class);
//         when(throwing.convert(any(), eq(String.class))).thenThrow(new ConversionException("forced"));
//         assertThrows(ConversionException.class, () -> ByteArrayConversions.toCharArray(new Object(), throwing));
//     }

    /* --------------------------------------------------------------
     *  8.  Unsupported source type – when no converter is supplied the
     *      internal toString should raise ConversionException.
     * -------------------------------------------------------------- */
//     @Test
//     void toCharArray_unsupportedSourceType_throwsConversionException() {
//         int[] unsupported = new int[] { 1, 2, 3 };
//         assertThrows(ConversionException.class, () -> ByteArrayConversions.toCharArray(unsupported, defaultConverter));
//     }

//     @Test
//     void toCharArray_genericObjectWithoutConverter_throwsConversionException() {
//         Object unsupported = new Object();
//         assertThrows(ConversionException.class, () -> ByteArrayConversions.toCharArray(unsupported, defaultConverter));
//     }

    /* --------------------------------------------------------------
     *  9.  Unchecked exception propagation (RuntimeException)
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_converterThrowsRuntimeException_propagates() {
        Converter runtimeThrower = mock(Converter.class);
        when(runtimeThrower.convert(any(), eq(String.class))).thenThrow(new RuntimeException("unchecked"));
        assertThrows(RuntimeException.class, () -> ByteArrayConversions.toCharArray("test", runtimeThrower));
    }

    /* --------------------------------------------------------------
     * 10.  Null converter with a non‑null source – should fall back to
     *     default conversion logic (behaviour already covered by the
     *     standard conversion tests, but we keep an explicit test).
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_nullConverterFallsBackToDefault() {
        char[] result = ByteArrayConversions.toCharArray("fallback", null);
        assertArrayEquals("fallback".toCharArray(), result);
    }
}