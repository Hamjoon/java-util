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
import com.cedarsoftware.util.StringUtilities;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toString_Test {

    /**
     * Mocked {@link Converter} used in all test cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // By default the converter will return UTF‑8 – individual tests can override this.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated.
        reset(mockConverter, mockOptions);
    }

    /**
     * Provides a set of normal conversion scenarios:
     * <ul>
     *   <li>null source (should return EMPTY without touching the converter)</li>
     *   <li>ASCII bytes → "Hello"</li>
     *   <li>UTF‑8 multibyte character "ñ"</li>
     *   <li>ISO‑8859‑1 single‑byte character "ñ"</li>
     *   <li>Empty byte array → empty string</li>
     * </ul>
     */
    private static Stream<Arguments> provideToStringNormalCases() {
        return Stream.of(// description, source bytes, charset to use (null = default), expected result
        Arguments.of("null source returns EMPTY", null, StandardCharsets.UTF_8, StringUtilities.EMPTY), Arguments.of("ASCII bytes -> Hello", "Hello".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8, "Hello"), Arguments.of("UTF‑8 multibyte ñ", new byte[] { (byte) 0xC3, (byte) 0xB1 }, StandardCharsets.UTF_8, "ñ"), Arguments.of("ISO‑8859‑1 single‑byte ñ", new byte[] { (byte) 0xF1 }, StandardCharsets.ISO_8859_1, "ñ"), Arguments.of("empty byte array -> empty string", new byte[0], StandardCharsets.UTF_8, ""));
    }

    @Test
    void toString_withNonNullByteArray_returnsCorrectString() {
        // GIVEN
        byte[] source = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        // WHEN
        String result = ByteArrayConversions.toString(source, mockConverter);
        // THEN
        assertEquals("Hello, world!", result);
        // Verify that the converter's charset was consulted.
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toString_withNullByteArray_returnsEmptyString() {
        // GIVEN
        // explicit null to trigger the EMPTY path
        byte[] source = null;
        // WHEN
        String result = ByteArrayConversions.toString(source, mockConverter);
        // THEN
        assertEquals(StringUtilities.EMPTY, result);
        // Even though the source is null, the method still asks the converter for options
        // before deciding to return EMPTY, so we verify the interaction.
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toString_withCustomCharset_respectsCharset() {
        // GIVEN
        Charset iso = StandardCharsets.ISO_8859_1;
        when(mockOptions.getCharset()).thenReturn(iso);
        // The byte 0xE9 is 'é' in ISO‑8859‑1 but a different character in UTF‑8.
        byte[] source = { (byte) 0xE9 };
        // WHEN
        String result = ByteArrayConversions.toString(source, mockConverter);
        // THEN
        assertEquals("é", result);
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToStringNormalCases")
    void toString_normalCases(String description, byte[] source, Charset charset, String expected) {
        // Arrange – stub the charset only when a non‑null source is supplied
        if (source != null) {
            when(mockOptions.getCharset()).thenReturn(charset);
        }
        // Act
        String result = ByteArrayConversions.toString(source, mockConverter);
        // Assert
        assertEquals(expected, result, description);
        if (source == null) {
            // When source is null the method must not touch the converter.
            verifyNoInteractions(mockConverter);
            verifyNoInteractions(mockOptions);
        } else {
            // For non‑null sources the converter's charset must be consulted.
            verify(mockConverter).getOptions();
            verify(mockOptions).getCharset();
        }
    }

    @Test
    void toString_nullSource_nullConverter_returnsEmptyWithoutNPE() {
        // GIVEN
        byte[] source = null;
        Converter nullConverter = null;
        // WHEN
        String result = ByteArrayConversions.toString(source, nullConverter);
        // THEN
        assertEquals(StringUtilities.EMPTY, result);
        // No interaction with a converter is possible because it is null.
    }

    @Test
    void toString_nonByteArray_throwsClassCastException() {
        // GIVEN
        Object notAByteArray = "testString";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toString(notAByteArray, mockConverter), "Passing a non‑byte[] should result in ClassCastException");
        // The cast fails before any interaction with the converter.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_nonNullSource_nullConverter_throwsNullPointerException() {
        // GIVEN
        byte[] source = new byte[] { 65, 66 };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, null), "A null Converter should cause NPE when the method tries to call getOptions()");
    }

    @Test
    void toString_nonNullSource_converterReturnsNullOptions_throwsNullPointerException() {
        // GIVEN
        byte[] source = new byte[] { 65, 66 };
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, mockConverter), "Null options should cause NPE when getCharset() is invoked");
        // the call is made
        verify(mockConverter).getOptions();
    }

    @Test
    void toString_nonNullSource_optionsReturnsNullCharset_throwsNullPointerException() {
        // GIVEN
        byte[] source = new byte[] { 65, 66 };
        // charset is null
        when(mockOptions.getCharset()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, mockConverter), "A null Charset should cause NPE inside the String constructor");
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }

    @Test
    void toString_nonNullSource_charsetProviderThrowsException_propagatesException() {
        // GIVEN
        // "AB"
        byte[] source = new byte[] { 0x41, 0x42 };
        when(mockOptions.getCharset()).thenThrow(new IllegalStateException("charset error"));
        // mockConverter already returns mockOptions via setup
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ByteArrayConversions.toString(source, mockConverter), "Exception from getCharset() should be propagated");
        assertEquals("charset error", ex.getMessage());
        verify(mockConverter).getOptions();
        verify(mockOptions).getCharset();
    }
}