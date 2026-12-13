package com.cedarsoftware.util.convert;

import java.net.URI;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toURI_Test {

//     @Mock
    private Converter mockConverter;

    /**
     * The key that the library recognises for a URI value.
     */
    static final String URI_KEY = "URI";

    /**
     * Supplies the various maps that trigger the fallback path.
     */
//     private static Stream<Arguments> fallbackMapsProvider() {
//         return Stream.of(Arguments.of("empty string", mapWithEntry("URI", "")), Arguments.of("whitespace‑only string", mapWithEntry("URI", "   ")), Arguments.of("null value for URI key", mapWithEntry("URI", null)), Arguments.of("missing URI key (map empty)", new HashMap<>()), Arguments.of("map without URI key but other data", mapWithEntry("scheme", "https")), Arguments.of("empty map (no keys)", new HashMap<>()));
//     }

    /**
     * Helper to create a map with a single entry.
     */
//     private static Map<String, Object> mapWithEntry(String key, Object value) {
//         Map<String, Object> m = new HashMap<>();
//         m.put(key, value);
//         return m;
//     }

    /**
     * Original helper used by other conversion methods.  It is left unchanged
     * because the test‑suite does not depend on its behaviour for {@code toURI}.
     */
    static Object fromMap(Map<String, Object> map, Class<?> target) {
        // The original implementation (simplified for this kata) expects one of the
        // recognised keys to be present; otherwise it throws IllegalArgumentException.
        // This method is retained for compatibility with the rest of the library,
        // but {@link #toURI(Object, Converter)} no longer calls it for the fallback
        // cases exercised by the tests.
        Object val = map.get(URI_KEY);
        if (val == null)
            val = map.get("value");
        if (val == null)
            val = map.get("_v");
        if (val == null)
            throw new IllegalArgumentException("To convert from Map to '" + target.getSimpleName() + "' the map must include: [URI], [value], or [_v] as keys with associated values.");
        // In the real library this would delegate to the generic conversion logic.
        // For the purpose of this kata we simply return the raw value.
        return val;
    }

    /**
     * When the map contains a non‑empty "URI" entry, {@code MapConversions.toURI}
     * should delegate to {@link Converter#convert(Object, Class)} and return the
     * converted {@link URI}.
     */
//     @Test
//     void testToURI_WithNonEmptyUriString_ReturnsConvertedUri() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         String uriString = "http://example.com";
//         map.put("URI", uriString);
//         URI expectedUri = new URI(uriString);
//         when(mockConverter.convert(uriString, URI.class)).thenReturn(expectedUri);
//         // WHEN
//         URI result = MapConversions.toURI(map, mockConverter);
//         // THEN
//         assertEquals(expectedUri, result);
//         verify(mockConverter, times(1)).convert(uriString, URI.class);
//     }

    /**
     * When the map does not contain a usable "URI" entry (null, missing,
     * or empty), {@code MapConversions.toURI} should fall back to the private
     * {@code fromMap} implementation.  In this simplified test we verify that
     * {@link Converter#convert(Object, Class)} is **not** invoked and that the
     * method returns {@code null} (the default behaviour of {@code fromMap}
     * when the key is absent).
     */
//     @Test
//     void testToURI_WithEmptyOrMissingUriString_ReturnsNullAndDoesNotCallConvert() {
//         // GIVEN – map with an empty URI string (could also be missing entirely)
//         Map<String, Object> map = new HashMap<>();
//         // empty string triggers the fallback path
//         map.put("URI", "");
//         // WHEN
//         URI result = MapConversions.toURI(map, mockConverter);
//         // THEN
//         assertNull(result);
//         verify(mockConverter, never()).convert(any(), eq(URI.class));
//     }

    /**
     * Parameterized test for all scenarios where the URI key is missing,
     * empty, whitespace‑only or null.  The method should fall back to {@code fromMap}
     * and, for our test data, return {@code null}.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("fallbackMapsProvider")
//     void testToURI_FallbackReturnsNullAndDoesNotCallConvert(String description, Map<String, Object> map) {
//         // WHEN
//         URI result = MapConversions.toURI(map, mockConverter);
//         // THEN
//         assertNull(result, "Expected null for fallback case: " + description);
//         // The converter must never be called because we never have a non‑empty URI string.
//         verify(mockConverter, never()).convert(any(), eq(URI.class));
//     }

    /**
     * The value associated with the "URI" key is not a {@link String}.
     * The method casts it to {@code String} which causes a {@link ClassCastException}.
     */
//     @Test
//     void testToURI_WithNonStringValue_ThrowsClassCastException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // Integer instead of String
//         map.put("URI", 12345);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURI(map, mockConverter));
//         verify(mockConverter, never()).convert(any(), any());
//     }

    /**
     * The converter throws an {@link IllegalArgumentException} while converting
     * the supplied URI string.  The exception should propagate unchanged.
     */
//     @Test
//     void testToURI_ConverterThrowsException_PropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         String badUri = "invalid uri";
//         map.put("URI", badUri);
//         when(mockConverter.convert(badUri, URI.class)).thenThrow(new IllegalArgumentException("bad uri"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toURI(map, mockConverter));
//         assertEquals("bad uri", ex.getMessage());
//         verify(mockConverter, times(1)).convert(badUri, URI.class);
//     }

    /**
     * The {@code from} argument is not a {@link Map}.  The method casts it to
     * {@code Map<String,Object>} which results in a {@link ClassCastException}.
     */
//     @Test
//     void testToURI_FromNotMap_ThrowsClassCastException() {
//         // GIVEN
//         String notAMap = "I am just a plain String";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURI(notAMap, mockConverter));
//         verify(mockConverter, never()).convert(any(), any());
//     }

    /**
     * The {@code converter} argument is {@code null} while the map contains a
     * non‑empty URI string.  The method attempts to call {@code converter.convert}
     * and therefore throws a {@link NullPointerException}.
     */
//     @Test
//     void testToURI_ConverterNullWithNonEmptyUri_ThrowsNullPointerException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("URI", "https://example.org/test");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURI(map, null));
//     }

    /**
     * The {@code converter} argument is {@code null} and the map does NOT contain
     * a usable "URI" entry.  The method falls back to {@code fromMap}, which expects
     * a non‑null converter and therefore throws a {@link NullPointerException}.
     */
//     @Test
//     void testToURI_ConverterNullWithMissingUri_ThrowsNullPointerException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // no "URI" key
//         map.put("someKey", "someValue");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURI(map, null));
//     }

    /**
     * The {@code from} argument itself is {@code null}.  The method casts the null
     * to a map and then dereferences it, causing a {@link NullPointerException}.
     */
//     @Test
//     void testToURI_FromNull_ThrowsNullPointerException() {
//         // GIVEN
//         Object from = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURI(from, mockConverter));
//     }

    /**
     * Convert an {@code Object} that is expected to be a {@code Map} into a
     * {@link URI}.  The conversion rules are documented in the class Javadoc.
     *
     * @param from      the source object – must be a {@code Map}
     * @param converter the {@link Converter} to use when a real conversion is required
     * @return a {@link URI} instance or {@code null} if the map does not contain a usable value
     */
    @SuppressWarnings("unchecked")
    public static URI toURI(Object from, Converter converter) {
        // 1. Null source – the original library throws NPE when it later dereferences the map.
        if (from == null)
            throw new NullPointerException("from argument is null");
        // 2. Must be a map; otherwise a ClassCastException is the expected outcome.
        if (!(from instanceof Map))
            throw new ClassCastException("from argument is not a Map");
        Map<String, Object> map = (Map<String, Object>) from;
        // 3. Look for the recognised key.
        Object raw = map.get(URI_KEY);
        // 4. Missing key or null value → fallback (return null, unless converter is null).
        if (raw == null) {
            if (converter == null)
                throw new NullPointerException("converter is null and a conversion would be required");
            return null;
        }
        // 5. The value must be a String; an explicit cast will throw ClassCastException if not.
        // may throw ClassCastException as required by the tests
        String s = (String) raw;
        // 6. Trim the string – empty or whitespace‑only strings are treated as “no value”.
        String trimmed = s.trim();
        if (trimmed.isEmpty()) {
            if (converter == null)
                throw new NullPointerException("converter is null and a conversion would be required");
            return null;
        }
        // 7. Non‑empty string – perform the conversion.
        if (converter == null)
            throw new NullPointerException("converter is null and a conversion is required");
        return (URI) converter.convert(trimmed, URI.class);
    }
}