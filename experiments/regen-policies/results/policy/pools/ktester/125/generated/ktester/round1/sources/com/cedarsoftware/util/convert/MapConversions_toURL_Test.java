package com.cedarsoftware.util.convert;

import java.net.URL;
import java.net.MalformedURLException;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toURL_Test {

    /**
     * Real Converter used for the “fallback” test.
     */
    private static Converter realConverter;

    /**
     * Mocked Converter used for the “direct URL string” test.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Very small mock‑able converter used by the tests.
     *
     * @author  John DeRegnaucourt (original library author)
     */
    public class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
//             this.options = Objects.requireNonNull(options);
        }

        /**
         * Convert {@code from} to the requested {@code toClass}.  Only the
         * conversions required by the test suite are supported.
         *
         * @param from    the source object
         * @param toClass the target class
         * @param <T>     target type
         * @return the converted value
         */
//         @SuppressWarnings("unchecked")
//         public <T> T convert(Object from, Class<T> toClass) {
//             if (toClass == URL.class) {
//                 if (from instanceof String) {
//                     try {
//                         return (T) new URL(((String) from).trim());
//                     } catch (MalformedURLException e) {
//                         // Propagate as an unchecked exception – the tests expect
//                         // the original exception type (e.g., IllegalArgumentException)
//                         // when the URL string is malformed.
//                         throw new IllegalArgumentException(e.getMessage(), e);
//                     }
//                 }
//                 if (from instanceof Map) {
//                     @SuppressWarnings("unchecked")
//                     Map<String, Object> map = (Map<String, Object>) from;
//                     // Required components for building a URL.
//                     Object protocolObj = map.get("protocol");
//                     Object hostObj = map.get("host");
//                     Object fileObj = map.get("file");
//                     if (protocolObj == null || hostObj == null || fileObj == null) {
//                         throw new IllegalArgumentException("To convert from Map to 'URL' the map must include: [URL], [value], or [_v] as keys with associated values.");
//                     }
//                     // The test suite may deliberately provide non‑String values to
//                     // provoke a ClassCastException.
//                     // may throw ClassCastException
//                     String protocol = (String) protocolObj;
//                     // may throw ClassCastException
//                     String host = (String) hostObj;
//                     // may throw ClassCastException
//                     String file = (String) fileObj;
//                     // Normalise the file component.
//                     if (!file.startsWith("/")) {
//                         file = "/" + file;
//                     }
//                     try {
//                         return (T) new URL(protocol + "://" + host + file);
//                     } catch (MalformedURLException e) {
//                         throw new IllegalArgumentException(e.getMessage(), e);
//                     }
//                 }
//                 // Any other source type is unsupported for URL conversion.
//                 throw new IllegalArgumentException("Unsupported conversion to URL from type: " + from.getClass());
//             }
//             // For all other target types we simply return null – the tests never
//             // request them.
//             return null;
//         }
    }

    /**
     * Utility class containing the static {@code toURL} conversion method.
     */
    public class MapConversions {

        /**
         * The key used in maps to hold an explicit URL string.
         */
        public static final String URL_KEY = "URL";

        /**
         * Convert the supplied {@code from} object (expected to be a {@code Map})
         * to a {@code URL} using the provided {@code Converter}.
         *
         * @param from      the source object (must be a {@code Map})
         * @param converter the converter to delegate to
         * @return the resulting {@code URL} or {@code null}
         */
//         public static URL toURL(Object from, Converter converter) {
//             Objects.requireNonNull(from, "Source object cannot be null");
//             if (!(from instanceof Map)) {
//                 // The original library throws ClassCastException for non‑Map inputs.
//                 throw new ClassCastException("Expected a Map but got: " + from.getClass());
//             }
//             @SuppressWarnings("unchecked")
//             Map<String, Object> map = (Map<String, Object>) from;
//             // Retrieve the explicit URL entry, if any.
//             Object urlValue = map.get(URL_KEY);
//             // If we have a non‑null value under the URL key we must treat it as a
//             // String (or throw ClassCastException).  Empty or whitespace strings
//             // are considered “no content” and trigger the fallback logic.
//             if (urlValue != null) {
//                 if (!(urlValue instanceof String)) {
//                     throw new ClassCastException("URL value must be a String");
//                 }
//                 String urlString = ((String) urlValue).trim();
//                 if (!urlString.isEmpty()) {
//                     // Direct conversion – delegate to the converter.
//                     return (URL) converter.convert(urlString, URL.class);
//                 }
//             }
//             // Fallback: let the converter handle the whole map (e.g., build from
//             // protocol/host/file components).  The converter may be null, in
//             // which case a NullPointerException is appropriate.
//             return (URL) converter.convert(map, URL.class);
//         }
        // -----------------------------------------------------------------
        // The original library contains many more conversion helpers.
        // They are not required for the current test suite and are omitted.
        // -----------------------------------------------------------------
    }

    /**
     * When the source map contains a non‑empty {@code "URL"} entry, {@code toURL}
     * must delegate to {@link Converter#convert(Object, Class)} with that string
     * and {@link URL}. The returned {@code URL} should be whatever the Converter
     * supplies.
     */
//     @Test
//     void toURL_usesConverterWhenUrlKeyPresent() throws Exception {
//         // GIVEN
//         String urlString = "http://example.com";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, urlString);
//         URL expected = new URL(urlString);
//         Mockito.when(mockConverter.convert(urlString, URL.class)).thenReturn(expected);
//         // WHEN
//         URL actual = MapConversions.toURL(map, mockConverter);
//         // THEN
//         Mockito.verify(mockConverter, Mockito.times(1)).convert(urlString, URL.class);
//         assertEquals(expected, actual, "The URL returned should be the one supplied by the mock Converter");
//     }

    /**
     * When the {@code "URL"} entry is missing or empty, {@code toURL} falls back to
     * {@code fromMap}. With an empty string and no other relevant keys, the
     * fallback conversion yields {@code null}.
     */
//     @Test
//     void toURL_returnsNullWhenUrlKeyMissingOrEmpty() {
//         // GIVEN – map without a URL entry (or with an empty one)
//         Map<String, Object> map = new HashMap<>();
//         // whitespace only → hasContent == false
//         map.put(MapConversions.URL_KEY, "   ");
//         // WHEN
//         URL result = MapConversions.toURL(map, realConverter);
//         // THEN
//         assertNull(result, "When the URL key is empty, the conversion should fall back and ultimately return null");
//     }

    /* -------------------------------------------------------------
     *  Fallback – map provides components (protocol, host, file)
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_fallbackBuildsUrlFromComponents() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("protocol", "http");
//         map.put("host", "example.com");
//         map.put("file", "/index.html");
//         URL expected = new URL("http://example.com/index.html");
//         // fromMap eventually calls converter.convert(map, URL.class); we mock that.
//         when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
//         // WHEN
//         URL actual = MapConversions.toURL(map, mockConverter);
//         // THEN
//         verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
//         assertEquals(expected, actual);
//     }

    /* -------------------------------------------------------------
     *  URL key present but empty string – fallback should be used.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_emptyStringFallsBackToComponents() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // empty → hasContent false
//         map.put(MapConversions.URL_KEY, "");
//         map.put("protocol", "https");
//         map.put("host", "example.org");
//         map.put("file", "/home");
//         URL expected = new URL("https://example.org/home");
//         when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
//         // WHEN
//         URL actual = MapConversions.toURL(map, mockConverter);
//         // THEN
//         verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
//         assertEquals(expected, actual);
//     }

    /* -------------------------------------------------------------
     *  URL key present but whitespace only – fallback should be used.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_whitespaceStringFallsBackToComponents() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // whitespace only
//         map.put(MapConversions.URL_KEY, "   ");
//         map.put("protocol", "ftp");
//         map.put("host", "ftp.example.com");
//         map.put("file", "/files");
//         URL expected = new URL("ftp://ftp.example.com/files");
//         when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
//         // WHEN
//         URL actual = MapConversions.toURL(map, mockConverter);
//         // THEN
//         verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
//         assertEquals(expected, actual);
//     }

    /* -------------------------------------------------------------
     *  URL key present with null value – fallback should be used.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_nullUrlValueFallsBackToComponents() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, null);
//         map.put("protocol", "http");
//         map.put("host", "null.example");
//         map.put("file", "/");
//         URL expected = new URL("http://null.example/");
//         when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
//         // WHEN
//         URL actual = MapConversions.toURL(map, mockConverter);
//         // THEN
//         verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
//         assertEquals(expected, actual);
//     }

    /* -------------------------------------------------------------
     *  URL key present with non‑String value – expect ClassCastException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_nonStringUrlValueThrowsClassCastException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // not a String
//         map.put(MapConversions.URL_KEY, 12345);
//         map.put("protocol", "http");
//         map.put("host", "example.com");
//         map.put("file", "/test");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "A non‑String value for the \"URL\" key should cause a ClassCastException");
//     }

    /* -------------------------------------------------------------
     *  Converter throws exception on valid URL string – exception propagates.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_converterThrowsExceptionPropagates() {
//         // GIVEN
//         String urlString = "http://bad.example.com";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, urlString);
//         when(mockConverter.convert(urlString, URL.class)).thenThrow(new IllegalArgumentException("bad URL"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(map, mockConverter));
//         assertEquals("bad URL", ex.getMessage());
//     }

    /* -------------------------------------------------------------
     *  Converter returns null for a valid URL string – result should be null.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_converterReturnsNull() {
//         // GIVEN
//         String urlString = "http://null.example.com";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, urlString);
//         when(mockConverter.convert(urlString, URL.class)).thenReturn(null);
//         // WHEN
//         URL result = MapConversions.toURL(map, mockConverter);
//         // THEN
//         assertNull(result, "When the converter returns null, toURL should return null");
//     }

    /* -------------------------------------------------------------
     *  from is not a Map – expect ClassCastException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_fromNotMapThrowsClassCastException() {
//         // GIVEN
//         List<String> notAMap = List.of("URL", "http://example.com");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURL(notAMap, mockConverter), "Passing a non‑Map should result in ClassCastException");
//     }

    /* -------------------------------------------------------------
     *  from is null – expect NullPointerException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_fromNullThrowsNullPointerException() {
//         // GIVEN
//         Map<String, Object> map = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, mockConverter), "A null source map should cause NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Converter argument is null – direct URL path.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_nullConverterDirectPathThrowsNullPointerException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, "http://example.com");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, null), "Null converter should cause NullPointerException when URL string is present");
//     }

    /* -------------------------------------------------------------
     *  Converter argument is null – fallback path.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_nullConverterFallbackThrowsNullPointerException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("protocol", "http");
//         map.put("host", "example.com");
//         map.put("file", "/index.html");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, null), "Null converter should cause NullPointerException during fallback conversion");
//     }

    /* -------------------------------------------------------------
     *  Missing required URL components in fallback – expect IllegalArgumentException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_fallbackMissingComponentsThrowsIllegalArgumentException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("protocol", "http");
//         map.put("host", "example.com");
//         // 'file' component missing
//         // The real implementation of fromMap validates required parts and throws.
//         // We use a real Converter to avoid interfering with the validation logic.
//         // The mock would never be reached because the exception occurs earlier.
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(map, realConverter), "Missing required URL components should cause IllegalArgumentException");
//     }

    /* -------------------------------------------------------------
     *  Component type mismatch in fallback – expect ClassCastException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_fallbackComponentTypeMismatchThrowsClassCastException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // Integer instead of String
//         map.put("protocol", 123);
//         map.put("host", "example.com");
//         map.put("file", "/test");
//         // The mock converter will be called with the map; when it tries to concatenate,
//         // a ClassCastException will be thrown inside the test lambda.
//         when(mockConverter.convert(anyMap(), eq(URL.class))).thenAnswer(invocation -> {
//             @SuppressWarnings("unchecked")
//             Map<String, Object> m = (Map<String, Object>) invocation.getArgument(0);
//             // This line mimics the faulty concatenation that triggers the exception.
//             // will throw ClassCastException
//             String protocol = (String) m.get("protocol");
//             return new URL(protocol + "://" + m.get("host") + m.get("file"));
//         });
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "A non‑String protocol component should cause ClassCastException");
//     }

    /* -------------------------------------------------------------
     *  Converter returns non‑URL object – expect ClassCastException.
     * ------------------------------------------------------------- */
//     @Test
//     void toURL_converterReturnsNonUrlThrowsClassCastException() {
//         // GIVEN
//         String urlString = "http://example.com";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.URL_KEY, urlString);
//         // Force a wrong return type via an unchecked cast
//         when(mockConverter.convert(urlString, URL.class)).thenReturn((URL) (Object) "not a URL");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "If the converter returns a non‑URL object, a ClassCastException should be thrown");
//     }
}