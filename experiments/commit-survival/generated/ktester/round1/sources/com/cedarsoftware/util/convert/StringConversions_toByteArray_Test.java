package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteArray_Test {

    /**
     * Mocked {@link Converter} used to supply a {@link ConverterOptions} with a specific charset.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by the mocked {@link Converter}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Charset used for all test cases (UTF‑8).
     */
    private static final Charset TEST_CHARSET = StandardCharsets.UTF_8;

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – some tests (e.g., null converter) do not need these interactions.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getCharset()).thenReturn(TEST_CHARSET);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Provider for standard ASCII strings.
     */
    private static Stream<Arguments> standardStringProvider() {
        return Stream.of(Arguments.of("Hello", new byte[] { 72, 101, 108, 108, 111 }));
    }

    /**
     * Provider for charset‑specific cases.
     */
    private static Stream<Arguments> charsetSpecificProvider() {
        return Stream.of(// UTF‑8 – two‑byte sequence for 'é'
        Arguments.of("é", StandardCharsets.UTF_8, new byte[] { (byte) 0xC3, (byte) 0xA9 }), // ISO‑8859‑1 – single byte 0xE9 for 'é'
        Arguments.of("é", Charset.forName("ISO-8859-1"), new byte[] { (byte) 0xE9 }));
    }

    /**
     * Provider for non‑String inputs.
     */
    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(// "12345"
        Arguments.of(12345, new byte[] { 49, 50, 51, 52, 53 }), // "true"
        Arguments.of(true, new byte[] { 116, 114, 117, 101 }));
    }

    /**
     * Provider for special Unicode cases (surrogate pair, embedded NUL).
     */
    private static Stream<Arguments> specialUnicodeProvider() {
        return Stream.of(// Musical symbol G clef (U+1D11E) – 4‑byte UTF‑8 sequence
        Arguments.of("𝄞", new byte[] { (byte) 0xF0, (byte) 0x9D, (byte) 0x84, (byte) 0x9E }), // String starting with NUL character
        Arguments.of("\u0000test", new byte[] { 0, 116, 101, 115, 116 }));
    }

    @Test
    void toByteArray_givenNullInput_returnsEmptyArray() {
        // Act
        byte[] result = StringConversions.toByteArray(null, mockConverter);
        // Assert
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Empty input must yield an empty byte array");
        // No interaction verification – the implementation short‑circuits for null input.
    }

    @Test
    void toByteArray_givenEmptyString_returnsEmptyArray() {
        // Arrange
        String empty = "";
        // Act
        byte[] result = StringConversions.toByteArray(empty, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(0, result.length);
        // No interaction verification – the implementation short‑circuits for empty strings.
    }

    @Test
    void toByteArray_givenSimpleString_returnsEncodedBytes() {
        // Arrange
        String input = "Hello, World!";
        // Act
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        // Assert
        assertArrayEquals(input.getBytes(TEST_CHARSET), result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_givenUnicodeString_returnsEncodedBytes() {
        // Arrange
        // contains accented e, Greek pi, and an emoji
        String input = "Café π 😀";
        // Act
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        // Assert
        assertArrayEquals(input.getBytes(TEST_CHARSET), result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_givenNonStringObject_usesObjectToString() {
        // Arrange: an Integer – StringConversions.asString is expected to call toString()
        Integer number = 42;
        String expectedString = number.toString();
        // Act
        byte[] result = StringConversions.toByteArray(number, mockConverter);
        // Assert
        assertArrayEquals(expectedString.getBytes(TEST_CHARSET), result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "Standard string ''{0}'' → expected bytes {1}")
    @MethodSource("standardStringProvider")
    void toByteArray_standardStringConversion(String input, byte[] expected) {
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        assertArrayEquals(expected, result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "Charset ''{1}'' conversion of ''{0}'' → {2}")
    @MethodSource("charsetSpecificProvider")
    void toByteArray_charsetSpecificConversion(String input, Charset charset, byte[] expected) {
        // Re‑configure the mock to return the desired charset for this test case.
        when(mockOptions.getCharset()).thenReturn(charset);
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        assertArrayEquals(expected, result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "Non‑String input {0} → expected bytes {1}")
    @MethodSource("nonStringProvider")
    void toByteArray_nonStringInputConversion(Object input, byte[] expected) {
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        assertArrayEquals(expected, result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "Special Unicode ''{0}'' → expected bytes {1}")
    @MethodSource("specialUnicodeProvider")
    void toByteArray_specialUnicodeCases(String input, byte[] expected) {
        byte[] result = StringConversions.toByteArray(input, mockConverter);
        assertArrayEquals(expected, result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toByteArray_nullConverter_throwsNPE() {
        // No mocking – pass a null converter directly.
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray("test", null), "Calling with a null Converter should throw NPE");
    }

    @Test
    void toByteArray_converterReturnsNullOptions_throwsNPE() {
        // Configure the converter mock to return null for getOptions()
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray("test", mockConverter), "Null options should cause NPE when getCharset() is invoked");
        verify(mockConverter).getOptions();
        // No interaction with mockOptions because it is never retrieved.
    }

    @Test
    void toByteArray_optionsReturnNullCharset_throwsNPE() {
        // Configure the options mock to return null charset.
        when(mockOptions.getCharset()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray("test", mockConverter), "Null charset should cause NPE inside String.getBytes(Charset)");
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }
}
