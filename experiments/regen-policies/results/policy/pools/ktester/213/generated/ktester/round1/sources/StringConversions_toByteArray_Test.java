package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteArray_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> charset
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default charset for most tests
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockConverter, mockOptions);
    }

    /**
     * Provides a stream of arguments: source object, charset to use,
     * and a short description for readability.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Integer → "12345" using UTF‑8
        Arguments.of(12345, StandardCharsets.UTF_8, "Integer source, UTF‑8"), // ISO‑8859‑1 charset with a single non‑ASCII character "ä"
        Arguments.of("ä", StandardCharsets.ISO_8859_1, "ISO‑8859‑1, single character ä"), // UTF‑8 charset with the same character "ä"
        Arguments.of("ä", StandardCharsets.UTF_8, "UTF‑8, single character ä"), // StringBuilder (CharSequence) → "builder" using UTF‑8
        Arguments.of(new StringBuilder("builder"), StandardCharsets.UTF_8, "StringBuilder source, UTF‑8"), // Object with toString() returning null → should produce empty array
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, StandardCharsets.UTF_8, "Object with null toString, UTF‑8"), // Object with toString() returning empty string → empty array
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return "";
            }
        }, StandardCharsets.UTF_8, "Object with empty toString, UTF‑8"), // Surrogate‑pair character U+1D11E (musical symbol G clef) using UTF‑8
        Arguments.of("\uD834\uDD1E", StandardCharsets.UTF_8, "Surrogate pair (𝄞), UTF‑8"), // Euro sign using ISO‑8859‑15 (where € = 0xA4)
        Arguments.of("€", Charset.forName("ISO-8859-15"), "Euro sign, ISO‑8859‑15"), // ASCII‑only string with US‑ASCII charset
        Arguments.of("test", StandardCharsets.US_ASCII, "ASCII string, US‑ASCII"), // Japanese Hiragana string using UTF‑8
        Arguments.of("こんにちは", StandardCharsets.UTF_8, "Japanese Hiragana, UTF‑8"));
    }

    @Test
    void toByteArray_givenNull_returnsEmptyByteArray() {
        // GIVEN
        Object from = null;
        // WHEN
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        // THEN
        assertArrayEquals(EMPTY_BYTE_ARRAY, result, "Converting a null value should return the shared EMPTY_BYTE_ARRAY constant");
        // Verify that charset lookup is never performed for a null source
        verifyNoInteractions(mockOptions);
    }

    @Test
    void toByteArray_givenEmptyString_returnsEmptyByteArray() {
        // GIVEN
        Object from = "";
        // WHEN
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        // THEN
        assertArrayEquals(EMPTY_BYTE_ARRAY, result, "Converting an empty string should return the shared EMPTY_BYTE_ARRAY constant");
        // Charset should not be consulted because the method returns early
        verifyNoInteractions(mockOptions);
    }

    @Test
    void toByteArray_givenNonEmptyString_usesCharsetFromConverterOptions() {
        // GIVEN
        // contains a non‑ASCII character to prove charset handling
        String source = "Café";
        Charset charset = StandardCharsets.ISO_8859_1;
        when(mockOptions.getCharset()).thenReturn(charset);
        // WHEN
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        // THEN
        assertArrayEquals(source.getBytes(charset), result, "The byte array should be produced using the charset supplied by ConverterOptions");
        // Verify that charset was indeed requested
        verify(mockOptions, times(1)).getCharset();
    }

    @Test
    void toByteArray_givenNonEmptyString_defaultUtf8Charset() {
        // GIVEN
        String source = "Hello World";
        // WHEN
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        // THEN
        assertArrayEquals(source.getBytes(StandardCharsets.UTF_8), result, "When no explicit charset is set, the default UTF‑8 charset should be used");
        verify(mockOptions, times(1)).getCharset();
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void toByteArray_successfulConversions(Object from, Charset charset, String description) {
        // Arrange: configure the mock to return the desired charset
        when(mockOptions.getCharset()).thenReturn(charset);
        // Act
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        // Assert
        // Determine the expected byte array using the same conversion logic as the method under test
        String asString = StringConversions.asString(from);
        byte[] expected = (asString == null || asString.isEmpty()) ? EMPTY_BYTE_ARRAY : asString.getBytes(charset);
        assertArrayEquals(expected, result, () -> "Failed for case: " + description);
        verify(mockOptions, atLeastOnce()).getCharset();
    }

    @Test
    void toByteArray_nullConverter_throwsNullPointerException() {
        // GIVEN
        Object from = "any";
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, nullConverter), "Passing a null Converter should result in NPE");
    }

    @Test
    void toByteArray_converterReturnsNullOptions_throwsNullPointerException() {
        // GIVEN
        Object from = "any";
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, mockConverter), "If Converter.getOptions() returns null, a NPE is expected");
    }

    @Test
    void toByteArray_optionsReturnNullCharset_throwsNullPointerException() {
        // GIVEN
        Object from = "any";
        // charset is null
        when(mockOptions.getCharset()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, mockConverter), "If ConverterOptions.getCharset() returns null, String.getBytes(null) throws NPE");
    }

    @Test
    void toByteArray_sourceToStringThrowsException_propagatesException() {
        // GIVEN
        Object from = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        // Charset does not matter; default UTF‑8 is fine
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toByteArray(from, mockConverter), "Exception from source object's toString() should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
