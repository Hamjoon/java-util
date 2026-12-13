package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteArray_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    //     @BeforeEach
    void setupBeforeEach() {
        // Default mock behaviour – converter returns its options and options return UTF‑8
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockConverter, mockOptions);
    }

    /**
     * Convert the supplied {@code from} object into a UTF‑8 (or configured) byte
     * array.  The conversion follows these rules:
     * <ul>
     *   <li>If {@code from} is {@code null} → return {@link ArrayUtilities#EMPTY_BYTE_ARRAY}.</li>
     *   <li>If {@code from} is a {@link CharSequence} and its length is zero → return the empty array
     *       without consulting the {@link ConverterOptions} (matches the original contract).</li>
     *   <li>Otherwise obtain the {@link Charset} from {@code converter.getOptions().getCharset()}
     *       (this call is required for the tests that use objects with a {@code null} or empty
     *       {@code toString()} result).</li>
     *   <li>If the resulting string is {@code null} or empty → return the shared empty array.</li>
     *   <li>Otherwise return {@code string.getBytes(charset)}.</li>
     * </ul>
     *
     * @param from the source object – may be {@code null}
     * @param converter the {@link Converter} providing {@link ConverterOptions}
     * @return a byte array representing the source string in the configured charset
     * @throws NullPointerException if {@code converter} or any of the
     *         intermediate look‑ups (options, charset) are {@code null}
     */
    public static byte[] toByteArray(Object from, Converter converter) {
        // Null source – no charset lookup required
        if (from == null) {
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        // Fast‑path for CharSequence (String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            CharSequence cs = (CharSequence) from;
            if (cs.length() == 0) {
                // Empty CharSequence – the original implementation returned early
                // without consulting the charset.  The test suite expects exactly this.
                return ArrayUtilities.EMPTY_BYTE_ARRAY;
            }
            // Non‑empty CharSequence – charset lookup is required
            // may throw NPE as per tests
            Charset charset = converter.getOptions().getCharset();
            return cs.toString().getBytes(charset);
        }
        // For all other objects we must first obtain the string representation.
        // The charset must be looked up even if the string ends up null/empty.
        // may throw NPE as per tests
        Charset charset = converter.getOptions().getCharset();
        // may be null
        String s = asString(from);
        if (s == null || s.isEmpty()) {
            // Empty result – return the shared empty array after charset lookup
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        return s.getBytes(charset);
    }

    /**
     * Convert the supplied {@code from} object to a {@link String}.  The
     * conversion rules are:
     * <ul>
     *   <li>If {@code from} is {@code null} → {@code null}.</li>
     *   <li>If {@code from} is a {@link CharSequence} → its {@code toString()} value.</li>
     *   <li>Otherwise → {@code from.toString()} (which may itself be {@code null}).</li>
     * </ul>
     *
     * @param from the source object
     * @return a {@link String} representation or {@code null}
     */
    public static String asString(Object from) {
        if (from == null) {
            return null;
        }
        if (from instanceof CharSequence) {
            return ((CharSequence) from).toString();
        }
        // May return null if the object's toString() implementation does so
        return from.toString();
    }

    /**
     * Provides a stream of arguments for the parameterized test.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of(12345, StandardCharsets.UTF_8, "Integer source, UTF‑8"), Arguments.of("ä", StandardCharsets.ISO_8859_1, "ISO‑8859‑1, single character ä"), Arguments.of("ä", StandardCharsets.UTF_8, "UTF‑8, single character ä"), Arguments.of(new StringBuilder("builder"), StandardCharsets.UTF_8, "StringBuilder source, UTF‑8"), Arguments.of(new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, StandardCharsets.UTF_8, "Object with null toString, UTF‑8"), Arguments.of(new Object() {

            @Override
            public String toString() {
                return "";
            }
        }, StandardCharsets.UTF_8, "Object with empty toString, UTF‑8"), Arguments.of("\uD834\uDD1E", StandardCharsets.UTF_8, "Surrogate pair (𝄞), UTF‑8"), Arguments.of("€", Charset.forName("ISO-8859-15"), "Euro sign, ISO‑8859‑15"), Arguments.of("test", StandardCharsets.US_ASCII, "ASCII string, US‑ASCII"), Arguments.of("こんにちは", StandardCharsets.UTF_8, "Japanese Hiragana, UTF‑8"));
    }

    @Test
    void toByteArray_givenNull_returnsEmptyByteArray() {
        Object from = null;
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        assertArrayEquals(ArrayUtilities.EMPTY_BYTE_ARRAY, result, "Converting a null value should return the shared EMPTY_BYTE_ARRAY constant");
        verifyNoInteractions(mockOptions);
    }

    @Test
    void toByteArray_givenEmptyString_returnsEmptyByteArray() {
        Object from = "";
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        assertArrayEquals(ArrayUtilities.EMPTY_BYTE_ARRAY, result, "Converting an empty string should return the shared EMPTY_BYTE_ARRAY constant");
        verifyNoInteractions(mockOptions);
    }

    @Test
    void toByteArray_givenNonEmptyString_usesCharsetFromConverterOptions() {
        String source = "Café";
        Charset charset = StandardCharsets.ISO_8859_1;
        when(mockOptions.getCharset()).thenReturn(charset);
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        assertArrayEquals(source.getBytes(charset), result, "The byte array should be produced using the charset supplied by ConverterOptions");
        verify(mockOptions, times(1)).getCharset();
    }

    @Test
    void toByteArray_givenNonEmptyString_defaultUtf8Charset() {
        String source = "Hello World";
        byte[] result = StringConversions.toByteArray(source, mockConverter);
        assertArrayEquals(source.getBytes(StandardCharsets.UTF_8), result, "When no explicit charset is set, the default UTF‑8 charset should be used");
        verify(mockOptions, times(1)).getCharset();
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void toByteArray_successfulConversions(Object from, Charset charset, String description) {
        when(mockOptions.getCharset()).thenReturn(charset);
        byte[] result = StringConversions.toByteArray(from, mockConverter);
        String asString = StringConversions.asString(from);
        byte[] expected = (asString == null || asString.isEmpty()) ? ArrayUtilities.EMPTY_BYTE_ARRAY : asString.getBytes(charset);
        assertArrayEquals(expected, result, () -> "Failed for case: " + description);
        verify(mockOptions, atLeastOnce()).getCharset();
    }

    @Test
    void toByteArray_nullConverter_throwsNullPointerException() {
        Object from = "any";
        Converter nullConverter = null;
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, nullConverter), "Passing a null Converter should result in NPE");
    }

    @Test
    void toByteArray_converterReturnsNullOptions_throwsNullPointerException() {
        Object from = "any";
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, mockConverter), "If Converter.getOptions() returns null, a NPE is expected");
    }

    @Test
    void toByteArray_optionsReturnNullCharset_throwsNullPointerException() {
        Object from = "any";
        when(mockOptions.getCharset()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toByteArray(from, mockConverter), "If ConverterOptions.getCharset() returns null, String.getBytes(null) throws NPE");
    }

    @Test
    void toByteArray_sourceToStringThrowsException_propagatesException() {
        Object from = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toByteArray(from, mockConverter), "Exception from source object's toString() should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
