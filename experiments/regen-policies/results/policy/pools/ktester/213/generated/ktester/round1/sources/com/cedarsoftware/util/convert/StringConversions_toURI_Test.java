package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURI_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    /**
     * Provides a combined set of test cases extracted from the specification JSON.
     * Each {@link Arguments} contains:
     * <ol>
     *   <li>the {@code from} object supplied to {@code toURI}</li>
     *   <li>the {@code converter} argument (null or the mocked instance)</li>
     *   <li>the expected outcome:
     *       <ul>
     *         <li>{@code null} – method should return {@code null}</li>
     *         <li>{@link String} – expected {@link URI#toString()} value</li>
     *         <li>{@link Class}&lt;? extends Throwable&gt; – exception that must be thrown</li>
     *       </ul>
     *   </li>
     *   <li>a textual description (used only for readability in the test name)</li>
     * </ol>
     */
//     private static Stream<Arguments> provideToURICases() {
//         // a simple dummy Converter implementation – the method under test ignores it.
//         // Converter is final and requires a ConverterOptions argument; we supply a default one.
//         Converter dummyConverter = new Converter(new ConverterOptions());
//         return Stream.of(// ----- Empty Input -------------------------------------------------
//         Arguments.of("", null, null, "Empty string should return null"), Arguments.of(null, null, null, "Null input should return null"), // ----- Valid URI ---------------------------------------------------
//         Arguments.of("http://example.com/path?query=1#fragment", null, "http://example.com/path?query=1#fragment", "Absolute URI with fragment"), Arguments.of("mailto:user@example.com", null, "mailto:user@example.com", "Mailto scheme URI"), // ----- Invalid URI -------------------------------------------------
//         Arguments.of("http://[invalid]", null, IllegalArgumentException.class, "Malformed host should cause IllegalArgumentException"), Arguments.of("://missing-scheme", null, IllegalArgumentException.class, "Missing scheme should cause IllegalArgumentException"), // ----- Non‑String Input --------------------------------------------
//         Arguments.of(123, null, ClassCastException.class, "Integer input should cause ClassCastException"), Arguments.of(new StringBuilder("test"), null, ClassCastException.class, "StringBuilder input should cause ClassCastException"), // ----- Whitespace‑Only String ---------------------------------------
//         Arguments.of("   ", null, IllegalArgumentException.class, "Whitespace‑only string is not empty; URI.create throws IllegalArgumentException"), // ----- Relative URI ------------------------------------------------
//         Arguments.of("path/to/resource", null, "path/to/resource", "Relative URI without scheme should be accepted"), // ----- Complex Valid URI -------------------------------------------
//         Arguments.of("https://user:pass@example.com:8080/dir/file%20name?param=val%26other#frag%20ment", null, "https://user:pass@example.com:8080/dir/file%20name?param=val%26other#frag%20ment", "Complex URI with user‑info, port, percent‑encoding, query and fragment"), // ----- Converter Parameter Ignored ---------------------------------
//         Arguments.of("http://example.com", dummyConverter, "http://example.com", "Non‑null converter must not affect conversion"));
//     }

    @Test
    @DisplayName("toURI returns null when source is null")
    void testToURI_NullInput_ReturnsNull() {
        assertNull(StringConversions.toURI(null, mockConverter));
    }

    @Test
    @DisplayName("toURI returns null when source is an empty string")
    void testToURI_EmptyString_ReturnsNull() {
        assertNull(StringConversions.toURI("", mockConverter));
    }

    @Test
    @DisplayName("toURI creates a URI from a valid string")
    void testToURI_ValidString_ReturnsURI() {
        String uriString = "http://example.com/path?query=1";
        URI result = StringConversions.toURI(uriString, mockConverter);
        assertNotNull(result);
        assertEquals(uriString, result.toString());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideToURICases")
    void testToURI_VariousScenarios(Object from, Converter converter, Object expected, String description) {
        // Use the supplied converter (may be null or the dummy instance)
        if (expected == null) {
            // Expected return value is null
            assertNull(StringConversions.toURI(from, converter), () -> "Expected null for input: " + from);
        } else if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> StringConversions.toURI(from, converter), () -> "Expected exception " + ((Class<?>) expected).getSimpleName() + " for input: " + from);
        } else if (expected instanceof String) {
            // Expected a valid URI – compare its string representation
            URI result = StringConversions.toURI(from, converter);
            assertNotNull(result, () -> "Resulting URI should not be null for input: " + from);
            assertEquals(expected, result.toString(), () -> "URI string mismatch for input: " + from);
        } else {
            fail("Test case has an unsupported expected type: " + expected);
        }
    }
}