package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURI_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by tests that need a non‑null converter.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a {@link ConverterOptions} instance; use the default options.
//         defaultConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies the exhaustive list of test cases described in the JSON
     * specification.  Each argument consists of:
     * <ul>
     *   <li>the {@code from} value (Object)</li>
     *   <li>the {@code Converter} instance (may be {@code null})</li>
     *   <li>the expected outcome:
     *       <ul>
     *         <li>a {@link URI} instance for successful conversion,</li>
     *         <li>{@code null} when the method should return {@code null}, or</li>
     *         <li>a {@link Class}&lt;? extends Throwable&gt; when an exception is expected.</li>
     *       </ul>
     *   </li>
     * </ul>
     */
//     private static Stream<Arguments> provideToURICases() {
//         return Stream.of(// 1. well‑formed absolute URI, null converter
//         Arguments.of("http://example.com/path?query=1", null, URI.create("http://example.com/path?query=1")), // 2. empty string → null
//         Arguments.of("", null, null), // 3. null input → null (StringUtilities treats null as empty)
//         Arguments.of(null, null, null), // 4. syntactically invalid URI → IllegalArgumentException
//         Arguments.of("ht tp://bad uri", null, IllegalArgumentException.class), // 5. relative URI (no scheme) → URI instance
//         Arguments.of("/relative/path", null, URI.create("/relative/path")), // 6. mailto URI → URI instance
//         Arguments.of("mailto:user@example.com", null, URI.create("mailto:user@example.com")), // 7. IPv6 host address → URI instance
//         Arguments.of("http://[2001:db8::1]/", null, URI.create("http://[2001:db8::1]/")), // 8. percent‑encoded space → URI instance
//         Arguments.of("http://example.com/space%20here", null, URI.create("http://example.com/space%20here")), // 9. whitespace‑only string → IllegalArgumentException (not considered empty)
//         Arguments.of("   ", null, IllegalArgumentException.class), // 10. non‑ASCII characters without encoding → IllegalArgumentException
//         Arguments.of("http://example.com/äöü", null, IllegalArgumentException.class), // 11. non‑String object (Integer) → ClassCastException
//         Arguments.of(12345, null, ClassCastException.class), // 12. non‑String object (StringBuilder) → ClassCastException
//         Arguments.of(new StringBuilder("http://example.com"), null, ClassCastException.class), // 13. non‑null Converter argument (ignored) → correct URI
//         Arguments.of("http://example.com", new Converter(new ConverterOptions()), URI.create("http://example.com")));
//     }

    @Test
    void toURI_WithValidString_ReturnsExpectedURI() {
        // GIVEN
        String input = "http://example.com/path?query=123";
        // WHEN
        URI result = StringConversions.toURI(input, defaultConverter);
        // THEN
        assertNotNull(result, "Resulting URI should not be null for a non‑empty string");
        assertEquals(input, result.toString(), "URI string representation should match the input");
    }

    @Test
    void toURI_WithEmptyString_ReturnsNull() {
        // GIVEN
        String input = "";
        // WHEN
        URI result = StringConversions.toURI(input, defaultConverter);
        // THEN
        assertNull(result, "Result should be null when the input string is empty");
    }

    @Test
    void toURI_WithNullString_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toURI(input, converter), "A null source should cause a NullPointerException because the method casts directly to String");
    }

    @Test
    void toURI_WithNullString_ReturnsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        URI result = StringConversions.toURI(input, defaultConverter);
        // THEN
        assertNull(result, "Result should be null when the input is null");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("provideToURICases")
    void toURI_ParameterizedTests(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> StringConversions.toURI(from, converter), () -> "Expected " + exceptionClass.getSimpleName() + " for input: " + from);
        } else {
            // Expected a normal return value (URI or null)
            URI result = StringConversions.toURI(from, converter);
            if (expected == null) {
                assertNull(result, "Result should be null for input: " + from);
            } else {
                assertNotNull(result, "Result should not be null for input: " + from);
                URI expectedUri = (URI) expected;
                assertEquals(expectedUri, result, () -> "URI mismatch for input: " + from);
            }
        }
    }
}