package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.Map;
import java.util.HashMap;
import java.net.URI;

@ExtendWith(MockitoExtension.class)
class MapConversions_toURL_Test {

    /**
     * Shared Converter instance used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor for ConverterOptions.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> directTypeProvider() {
        return Stream.of(// already a URL – should return the same instance
        Arguments.of(url("https://example.com"), "https://example.com"), // a valid String
        Arguments.of("https://example.org/path?query=1", "https://example.org/path?query=1"), // a URI instance
        Arguments.of(URI.create("https://example.net"), "https://example.net"));
    }

    private static Stream<Arguments> mapKeyPriorityProvider() {
        return Stream.of(// only "URL" key with a URL value
        Arguments.of(Map.of(MapConversions.URL_KEY, url("https://map-url.com")), "https://map-url.com"), // only "value" key with a String URL
        Arguments.of(Map.of(MapConversions.VALUE, "https://map-value.com"), "https://map-value.com"), // only "_v" key with a String URL
        Arguments.of(Map.of(MapConversions.V, "https://map-v.com"), "https://map-v.com"), // both "URL" and "value" – URL key wins
        Arguments.of(Map.of(MapConversions.VALUE, "https://ignored.com", MapConversions.URL_KEY, url("https://preferred.com")), "https://preferred.com"));
    }

    private static Stream<Arguments> mapFallbackProvider() {
        return Stream.of(// primary key null, secondary key valid String
        Arguments.of(Map.of(MapConversions.URL_KEY, null, MapConversions.VALUE, "https://fallback.com"), "https://fallback.com"), // primary & secondary null, tertiary key valid String
        Arguments.of(Map.of(MapConversions.URL_KEY, null, MapConversions.VALUE, null, MapConversions.V, "https://final-fallback.com"), "https://final-fallback.com"), // primary key holds a URI
        Arguments.of(Map.of(MapConversions.URL_KEY, URI.create("https://uri-as-url.com")), "https://uri-as-url.com"), // secondary key holds a URI
        Arguments.of(Map.of(MapConversions.VALUE, URI.create("https://value-uri.com")), "https://value-uri.com"), // tertiary key holds a URI
        Arguments.of(Map.of(MapConversions.V, URI.create("https://v-uri.com")), "https://v-uri.com"), // malformed String on primary key, valid on secondary
        Arguments.of(Map.of(MapConversions.URL_KEY, "not a url", MapConversions.VALUE, "https://good.com"), "https://good.com"), // map with unrelated keys plus a valid secondary key
        Arguments.of(Map.of("other", "https://ignored.com", MapConversions.VALUE, "https://chosen.com"), "https://chosen.com"), // both secondary and tertiary present – secondary wins
        Arguments.of(Map.of(MapConversions.VALUE, "https://first.com", MapConversions.V, "https://second.com"), "https://first.com"));
    }

//     private static Stream<Arguments> invalidInputProvider() {
//         return Stream.of(// unsupported type (Integer)
//         Arguments.of(12345, ConversionException.class), // map missing any of the URL_KEYS
//         Arguments.of(Map.of("someKey", "https://no-key.com"), ConversionException.class), // malformed String
//         Arguments.of("not a valid url!!!", MalformedURLException.class), // empty string
//         Arguments.of("", MalformedURLException.class), // whitespace only
//         Arguments.of("   ", MalformedURLException.class), // URI without scheme
//         Arguments.of(URI.create("example.com"), MalformedURLException.class));
//     }

    private static Stream<Arguments> unsupportedMapValueProvider() {
        return Stream.of(// primary key with Integer
        Arguments.of(Map.of(MapConversions.URL_KEY, 12345)), // secondary key with Boolean
        Arguments.of(Map.of(MapConversions.VALUE, true)), // all three keys with unsupported types
        Arguments.of(Map.of(MapConversions.URL_KEY, 1, MapConversions.VALUE, false, MapConversions.V, new Object())));
    }

    /**
     * Helper to create a URL without having to catch checked exception in test data.
     */
    private static URL url(String spec) {
        try {
            return new URL(spec);
        } catch (MalformedURLException e) {
            // Rethrow as unchecked – test data should always be valid.
            throw new IllegalArgumentException(e);
        }
    }

    @Test
    void toURL_fromString_returnsCorrectURL() throws MalformedURLException {
        String urlString = "http://example.com/path?query=1";
        URL result = MapConversions.toURL(urlString, converter);
        assertNotNull(result);
        assertEquals(new URL(urlString), result);
    }

    @Test
    void toURL_fromURL_returnsSameInstance() throws MalformedURLException {
        URL original = url("https://cedarsoftware.com");
        URL result = MapConversions.toURL(original, converter);
        // The conversion should simply return the original URL instance
        assertSame(original, result);
    }

    @Test
    void toURL_fromMapWithKeyURL_returnsCorrectURL() throws MalformedURLException {
        Map<String, Object> map = new HashMap<>();
        map.put("URL", "http://example.com");
        URL result = MapConversions.toURL(map, converter);
        assertNotNull(result);
        assertEquals(url("http://example.com"), result);
    }

    @Test
    void toURL_fromMapWithKeyValue_returnsCorrectURL() throws MalformedURLException {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "http://example.com");
        URL result = MapConversions.toURL(map, converter);
        assertNotNull(result);
        assertEquals(url("http://example.com"), result);
    }

    @Test
    void toURL_fromMapWithKeyV_returnsCorrectURL() throws MalformedURLException {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "http://example.com");
        URL result = MapConversions.toURL(map, converter);
        assertNotNull(result);
        assertEquals(url("http://example.com"), result);
    }

    @Test
    void toURL_nullInput_returnsNull() {
        URL result = MapConversions.toURL(null, converter);
        assertNull(result);
    }

    @Test
    void toURL_invalidString_throwsException() {
        String badUrl = "ht!tp://[invalid]";
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(badUrl, converter));
    }

    @Test
    void toURL_mapMissingSupportedKeys_returnsNull() {
        // Map contains unrelated keys; conversion should not find a URL and thus return null
        Map<String, Object> map = new HashMap<>();
        map.put("foo", "bar");
        URL result = MapConversions.toURL(map, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("directTypeProvider")
    void toURL_directTypes(Object from, String expectedUrl) throws Exception {
        URL result = MapConversions.toURL(from, converter);
        assertNotNull(result);
        assertEquals(url(expectedUrl), result);
    }

    @ParameterizedTest(name = "[{index}] map={0}")
    @MethodSource("mapKeyPriorityProvider")
    void toURL_mapKeyPriority(Map<String, Object> map, String expectedUrl) throws Exception {
        URL result = MapConversions.toURL(map, converter);
        assertNotNull(result);
        assertEquals(url(expectedUrl), result);
    }

    @ParameterizedTest(name = "[{index}] map={0}")
    @MethodSource("mapFallbackProvider")
    void toURL_mapFallback(Map<String, Object> map, String expectedUrl) throws Exception {
        URL result = MapConversions.toURL(map, converter);
        assertNotNull(result);
        assertEquals(url(expectedUrl), result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidInputProvider")
    void toURL_invalidInputs(Object from, Class<? extends Exception> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toURL(from, converter));
    }

    @Test
    void toURL_mapPrimaryMalformedOnly_throwsMalformedURLException() {
        Map<String, Object> map = Map.of(MapConversions.URL_KEY, "http://[invalid-ip]");
        assertThrows(MalformedURLException.class, () -> MapConversions.toURL(map, converter));
    }

    @Test
    void toURL_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toURL("https://example.com", null));
    }

//     @ParameterizedTest(name = "[{index}] map={0}")
//     @MethodSource("unsupportedMapValueProvider")
//     void toURL_unsupportedMapValues(Map<String, Object> map) {
//         assertThrows(ConversionException.class, () -> MapConversions.toURL(map, converter));
//     }

//     @Test
//     void toURL_allKeysNull_throwsConversionException() {
//         Map<String, Object> map = Map.of(MapConversions.URL_KEY, null, MapConversions.VALUE, null, MapConversions.V, null);
//         assertThrows(ConversionException.class, () -> MapConversions.toURL(map, converter));
//     }

    @Test
    void toURL_mapEmptyStringValue_throwsMalformedURLException() {
        Map<String, Object> map = Map.of(MapConversions.URL_KEY, "");
        assertThrows(MalformedURLException.class, () -> MapConversions.toURL(map, converter));
    }
}