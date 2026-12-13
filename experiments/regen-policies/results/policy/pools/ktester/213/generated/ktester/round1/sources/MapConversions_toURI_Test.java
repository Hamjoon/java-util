package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.nio.CharBuffer;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class MapConversions_toURI_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; we provide an anonymous
        // subclass of the abstract class.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        converter = null;
    }

    /**
     * Supplies test data for the parameterized test {@link #toURI_parameterized(Object, Converter, Object)}.
     */
    private static Stream<Arguments> uriTestProvider() {
        // Provide a default converter for the parameterized tests.
        Converter defaultConverter = new Converter(new ConverterOptions() {
        });
        // Direct type handling
        return Stream.of(// 1. Already a URI – same instance
        Arguments.of(URI.create("https://example.com/path"), defaultConverter, URI.create("https://example.com/path")), // 2. URL -> URI conversion
        Arguments.of(url("https://example.com/url"), defaultConverter, URI.create("https://example.com/url")), // 3. Map with primary key
        Arguments.of(Map.of(MapConversions.URI_KEY, "https://example.com/uriKey"), defaultConverter, URI.create("https://example.com/uriKey")), // 4. Map with secondary key
        Arguments.of(Map.of(MapConversions.VALUE, "https://example.com/valueKey"), defaultConverter, URI.create("https://example.com/valueKey")), // 5. Map with tertiary key
        Arguments.of(Map.of(MapConversions.V, "https://example.com/vKey"), defaultConverter, URI.create("https://example.com/vKey")), // 6. Map with all three keys – primary wins
        Arguments.of(Map.of(MapConversions.URI_KEY, "https://example.com/first", MapConversions.VALUE, "https://example.com/second", MapConversions.V, "https://example.com/third"), defaultConverter, URI.create("https://example.com/first")), // 7. Plain valid string
        Arguments.of("https://example.com/fromString", defaultConverter, URI.create("https://example.com/fromString")), // 8. Relative URI string
        Arguments.of("/relative/path", defaultConverter, URI.create("/relative/path")), // 9. CharSequence (StringBuilder)
        Arguments.of(new StringBuilder("https://example.com/fromStringBuilder"), defaultConverter, URI.create("https://example.com/fromStringBuilder")), // 10. CharSequence (CharBuffer)
        Arguments.of(CharBuffer.wrap("https://example.com/fromCharBuffer"), defaultConverter, URI.create("https://example.com/fromCharBuffer")), // 11. Map value already a URI
        Arguments.of(Map.of(MapConversions.URI_KEY, URI.create("https://example.com/uriObj")), defaultConverter, URI.create("https://example.com/uriObj")), // 12. Map value a URL
        Arguments.of(Map.of(MapConversions.VALUE, url("https://example.com/valueUrl")), defaultConverter, URI.create("https://example.com/valueUrl")), // 13. Map value a CharSequence (StringBuilder)
        Arguments.of(Map.of(MapConversions.URI_KEY, new StringBuilder("https://example.com/fromStringBuilderMap")), defaultConverter, URI.create("https://example.com/fromStringBuilderMap")));
    }

    /**
     * Small utility to create a URL without handling checked exceptions in test code.
     */
    private static URL url(String spec) {
        try {
            return new URL(spec);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("toURI returns the same URI instance when the source is already a URI")
    void toURI_givenUri_returnsSameInstance() {
        // GIVEN
        URI expected = URI.create("https://example.com/path?query=123");
        // WHEN
        URI actual = MapConversions.toURI(expected, converter);
        // THEN
        assertSame(expected, actual, "The returned URI should be the exact same instance");
    }

    @Test
    @DisplayName("toURI converts a Map containing a URI string under the 'URI' key")
    void toURI_givenMapWithUriKey_convertsToUri() {
        // GIVEN
        String uriString = "https://example.org/resource/42";
        Map<String, Object> map = new HashMap<>();
        // primary key
        map.put("URI", uriString);
        map.put("value", "https://should.not.be.used");
        map.put("_v", "https://also.not.used");
        // WHEN
        URI result = MapConversions.toURI(map, converter);
        // THEN
        assertNotNull(result, "Resulting URI must not be null");
        assertEquals(URI.create(uriString), result, "The URI should be created from the 'URI' key value");
    }

    @Test
    @DisplayName("toURI converts a Map containing a URI string under the 'value' key when 'URI' key is absent")
    void toURI_givenMapWithValueKey_convertsToUri() {
        // GIVEN
        String uriString = "http://localhost:8080/api";
        Map<String, Object> map = new HashMap<>();
        // secondary key
        map.put("value", uriString);
        // WHEN
        URI result = MapConversions.toURI(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(URI.create(uriString), result);
    }

    @Test
    @DisplayName("toURI converts a Map containing a URI string under the '_v' key when other keys are absent")
    void toURI_givenMapWithVKey_convertsToUri() {
        // GIVEN
        String uriString = "ftp://example.org/file.txt";
        Map<String, Object> map = new HashMap<>();
        // tertiary key
        map.put("_v", uriString);
        // WHEN
        URI result = MapConversions.toURI(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(URI.create(uriString), result);
    }

    @Test
    @DisplayName("toURI returns null when the source map does not contain any recognised URI keys")
    void toURI_givenMapWithoutUriKeys_returnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "not a uri");
        // WHEN
        URI result = MapConversions.toURI(map, converter);
        // THEN
        assertNull(result, "Conversion should yield null when no URI‑related keys are present");
    }

    @Test
    @DisplayName("toURI returns null when the source argument itself is null")
    void toURI_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        URI result = MapConversions.toURI(source, converter);
        // THEN
        assertNull(result, "Conversion of a null source should return null");
    }

    @ParameterizedTest(name = "{index}: toURI({0})")
    @MethodSource("uriTestProvider")
    @DisplayName("Parameterized conversion scenarios")
    void toURI_parameterized(Object from, Converter conv, Object expected) {
        Object result = MapConversions.toURI(from, conv);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Invalid URI string throws URISyntaxException")
    void toURI_invalidString_throwsURISyntaxException() {
        String bad = "not a valid uri!";
        // the library wraps URISyntaxException in a runtime conversion exception
        assertThrows(RuntimeException.class, () -> MapConversions.toURI(bad, converter), "Invalid URI string should cause a conversion exception");
    }

    @Test
    @DisplayName("Empty string value in map throws URISyntaxException")
    void toURI_mapEmptyString_throwsURISyntaxException() {
        Map<String, Object> map = Map.of(MapConversions.VALUE, "");
        assertThrows(RuntimeException.class, () -> MapConversions.toURI(map, converter), "Empty string should cause a conversion exception");
    }

    @Test
    @DisplayName("Whitespace‑only CharSequence throws URISyntaxException")
    void toURI_whitespaceString_throwsURISyntaxException() {
        String ws = "   ";
        assertThrows(RuntimeException.class, () -> MapConversions.toURI(ws, converter), "Whitespace only string should cause a conversion exception");
    }

    @Test
    @DisplayName("Null map value for recognised key throws IllegalArgumentException")
    void toURI_mapNullValue_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of(MapConversions.URI_KEY, null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, converter), "Null value for a recognised key must raise IllegalArgumentException");
    }

    @Test
    @DisplayName("Map without any recognised keys throws IllegalArgumentException")
    void toURI_mapMissingKeys_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("otherKey", "https://example.com/other");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, converter), "Missing recognised keys should raise IllegalArgumentException");
    }

    @Test
    @DisplayName("Empty map throws IllegalArgumentException")
    void toURI_emptyMap_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(Collections.emptyMap(), converter));
    }

    @Test
    @DisplayName("Unsupported source type (Integer) throws IllegalArgumentException")
    void toURI_unsupportedSourceType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(12345, converter));
    }

    @Test
    @DisplayName("Map value of unsupported type (Integer) throws IllegalArgumentException")
    void toURI_mapValueUnsupportedType_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of(MapConversions.VALUE, 12345);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, converter));
    }

    @Test
    @DisplayName("Array source type throws IllegalArgumentException")
    void toURI_arraySource_throwsIllegalArgumentException() {
        Object[] arr = new Object[] { "https://example.com/array" };
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(arr, converter));
    }

    @Test
    @DisplayName("Map with non‑String key throws IllegalArgumentException")
    void toURI_mapNonStringKey_throwsIllegalArgumentException() {
        Map<Integer, String> map = Collections.singletonMap(123, "https://example.com/nonStringKey");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, converter));
    }

    @Test
    @DisplayName("Null source with non‑null converter returns null")
    void toURI_nullSource_nonNullConverter_returnsNull() {
        assertNull(MapConversions.toURI(null, converter));
    }

    @Test
    @DisplayName("Null converter with pre‑checked URI returns the URI")
    void toURI_nullConverter_withAlreadyUri_returnsUri() {
        URI src = URI.create("https://example.com/alreadyUri");
        URI result = MapConversions.toURI(src, null);
        assertSame(src, result);
    }

    @Test
    @DisplayName("Null converter with URL source throws NullPointerException")
    void toURI_nullConverter_withUrl_throwsNPE() {
        URL src = url("https://example.com/fromUrl");
        assertThrows(NullPointerException.class, () -> MapConversions.toURI(src, null));
    }

//     @Test
//     @DisplayName("Custom converter that throws RuntimeException propagates")
//     void toURI_customConverter_throwsRuntimeException() {
//         Converter badConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             public <T> T convert(Object src, Class<T> target) {
//                 if (target == URI.class) {
//                     throw new RuntimeException("converter failure");
//                 }
//                 return super.convert(src, target);
//             }
//         };
//         assertThrows(RuntimeException.class, () -> MapConversions.toURI("https://example.com/custom", badConverter));
//     }

//     @Test
//     @DisplayName("Custom converter not invoked when source is already a URI")
//     void toURI_customConverter_notInvokedWhenSourceIsUri() {
//         Converter explodingConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             public <T> T convert(Object src, Class<T> target) {
//                 throw new RuntimeException("should not be called");
//             }
//         };
//         URI src = URI.create("https://example.com/uriNoConvert");
//         URI result = MapConversions.toURI(src, explodingConverter);
//         assertSame(src, result);
//     }

    @Test
    @DisplayName("Highest‑priority key null does NOT fallback – throws IllegalArgumentException")
    void toURI_primaryKeyNull_noFallback() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URI_KEY, null);
        map.put(MapConversions.VALUE, "https://example.com/secondary");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, converter));
    }
}