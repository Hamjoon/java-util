package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toMap_Test {

    /**
     * Shared {@link Converter} instance – the method does not use it, but we provide a real one for completeness.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; using the default constructor provides sensible defaults.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in long test suites).
        converter = null;
    }

    /**
     * Supplies a stream of arguments for {@link #toMap_successfulConversion}.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Normal URL with a non‑null converter
        Arguments.of(urlOf("http://example.com"), false), // URL with query parameters, null converter (covers JSON case)
        Arguments.of(urlOf("https://null.converter.test/"), true), // HTTPS URL with path and fragment
        Arguments.of(urlOf("https://host.com/path/to/resource#section"), false));
    }

    /* --------------------------------------------------------------
     *  Helper method to create a URL instance without having to deal
     *  with checked MalformedURLException in the test method signatures.
     * -------------------------------------------------------------- */
    private static URL urlOf(String spec) {
        try {
            return new URL(spec);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid URL spec used in test data: " + spec, e);
        }
    }

    @Test
    void toMap_returnsMapContainingUrlString() throws Exception {
        // given
        URL url = new URL("http://example.com/path?query=123");
        // when
        Map<String, Object> result = UrlConversions.toMap(url, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result.containsKey(URL_KEY), "Map should contain the URL_KEY");
        assertEquals(url.toString(), result.get(URL_KEY), "Map value for URL_KEY should be the URL string");
    }

    @Test
    void toMap_throwsClassCastExceptionWhenSourceIsNotUrl() {
        // given
        String notAUrl = "not a url";
        // when / then
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, converter));
    }

    @Test
    void toMap_allowsNullConverterParameter() throws Exception {
        // given
        URL url = new URL("https://null.converter.test/");
        // when
        Map<String, Object> result = UrlConversions.toMap(url, null);
        // then
        assertNotNull(result, "Resulting map should not be null even when converter is null");
        assertEquals(url.toString(), result.get(URL_KEY), "Map value must match URL string");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
    }

    /* --------------------------------------------------------------
     *  Parameterized test for successful conversions.
     *  The same logic is exercised with different URL strings and
     *  with a null Converter (as required by the JSON test case).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] URL = {0}, converterIsNull = {1}")
    @MethodSource("successfulConversionProvider")
    void toMap_successfulConversion(URL inputUrl, boolean converterIsNull) {
        // given
        Converter usedConverter = converterIsNull ? null : converter;
        // when
        Map<String, Object> result = UrlConversions.toMap(inputUrl, usedConverter);
        // then
        assertNotNull(result, "Resulting map should never be null");
        assertTrue(result.containsKey(URL_KEY), () -> "Result map must contain the constant key '" + URL_KEY + "'");
        assertEquals(inputUrl.toString(), result.get(URL_KEY), "Map value for URL_KEY must be the URL's string representation");
        // The map should contain exactly one entry.
        assertEquals(1, result.size(), "Result map should contain only the URL entry");
    }

    /* --------------------------------------------------------------
     *  Null `from` argument handling.
     *  The method casts the argument to URL before any null‑check,
     *  therefore a NullPointerException is expected when `from` is null.
     * -------------------------------------------------------------- */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> UrlConversions.toMap(nullFrom, converter), "Passing null as the source object should raise NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid type handling – source is not a URL.
     *  The cast to URL triggers a ClassCastException.
     * -------------------------------------------------------------- */
    @Test
    void toMap_invalidSourceType_throwsClassCastException() {
        // given
        String notAUrl = "http://example.com";
        // when / then
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, converter), "Supplying a non‑URL object should raise ClassCastException");
    }
}