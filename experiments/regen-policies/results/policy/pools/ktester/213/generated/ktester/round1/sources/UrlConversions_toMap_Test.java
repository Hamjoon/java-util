package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toMap_Test {

    @Mock
    private Converter // Converter is not used by the method but we provide a mock
    mockConverter;

    private Stream<Arguments> successfulConversions() {
        return Stream.of(// Simple HTTP URL
        Arguments.of(url("http://example.com/path?query=1"), null, "http://example.com/path?query=1"), // URL with user‑info, port and trailing slash – converter argument is a mock
        Arguments.of(url("https://user:pass@host:8080/"), mockConverter, "https://user:pass@host:8080/"), // IPv6 literal host
        Arguments.of(url("http://[2001:db8::1]/path"), null, "http://[2001:db8::1]/path"), // file‑protocol URL
        Arguments.of(url("file:///C:/path/to/file.txt"), null, "file:///C:/path/to/file.txt"), // Query string with percent‑encoded characters
        Arguments.of(url("http://example.com/search?q=hello%20world"), null, "http://example.com/search?q=hello%20world"), // URL without explicit path (no trailing slash)
        Arguments.of(url("http://example.com"), null, "http://example.com"));
    }

    private Stream<Arguments> nullInputCases() {
        return Stream.of(Arguments.of(null, null), Arguments.of(null, mockConverter));
    }

    private Stream<Arguments> invalidTypeCases() {
        return Stream.of(// String instead of URL
        Arguments.of("http://example.com", null), // Integer instead of URL
        Arguments.of(123, mockConverter));
    }

    /* --------------------------------------------------------------------- *
     *  Helper – creates a URL instance, wrapping checked exception as unchecked *
     * --------------------------------------------------------------------- */
    private static URL url(String spec) {
        try {
            return new URL(spec);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid URL used in test data: " + spec, e);
        }
    }

    @Test
    void toMap_withValidUrl_returnsMapContainingUrlString() throws MalformedURLException {
        // given
        URL url = new URL("https://example.com/path?query=123");
        // when
        Map<String, Object> result = UrlConversions.toMap(url, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URL_KEY), "Map should contain the URL_KEY");
        assertEquals(url.toString(), result.get(URL_KEY), "Map value should be the URL string");
    }

    @Test
    void toMap_withNullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> UrlConversions.toMap(nullSource, mockConverter), "Calling toMap with a null source should throw NPE");
    }

    @Test
    void toMap_withNonUrlSource_throwsClassCastException() {
        // given
        Object notAUrl = "not a url";
        // when / then
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, mockConverter), "Calling toMap with a non‑URL source should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Successful conversions – the URL is correctly stringified and stored *
     *  under the constant key {@link MapConversions#URL_KEY}.                *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversions")
    void toMap_successfulConversions(URL from, Converter converter, String expectedUrl) {
        // when
        Map<String, Object> result = UrlConversions.toMap(from, converter);
        // then – basic map contract
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URL_KEY), "Map must contain the URL_KEY");
        assertEquals(expectedUrl, result.get(URL_KEY), "Map value must be the URL string");
    }

    /* --------------------------------------------------------------------- *
     *  Null input handling – a null source must result in NPE                *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=null, converter={1}")
    @MethodSource("nullInputCases")
    void toMap_nullInput(Object from, Converter converter) {
        assertThrows(NullPointerException.class, () -> UrlConversions.toMap(from, converter), "Calling toMap with a null source should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Invalid type handling – non‑URL objects must trigger ClassCastException *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidTypeCases")
    void toMap_invalidType(Object from, Converter converter) {
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(from, converter), "Calling toMap with a non‑URL source should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Map content verification – ensure no extra data is injected          *
     * --------------------------------------------------------------------- */
    @Test
    void toMap_mapContainsExactlyOneEntry() throws MalformedURLException {
        // given
        URL url = new URL("https://user:pass@host:8080/");
        // when
        Map<String, Object> result = UrlConversions.toMap(url, mockConverter);
        // then
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(URL_KEY), "Map must contain the URL_KEY");
        assertEquals(url.toString(), result.get(URL_KEY), "Stored value must match the URL string");
    }
}
