package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toURL_Test {

    /**
     * Real Converter used for the “fallback” test.
     */
    private static Converter realConverter;

    /**
     * Mocked Converter used for the “direct URL string” test.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options – this is cheap and safe for the fallback test.
        // Converter requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
    }

    /**
     * When the source map contains a non‑empty {@code "URL"} entry, {@code toURL}
     * must delegate to {@link Converter#convert(Object, Class)} with that string
     * and {@link URL}. The returned {@code URL} should be whatever the Converter
     * supplies.
     */
    @Test
    void toURL_usesConverterWhenUrlKeyPresent() throws Exception {
        // GIVEN
        String urlString = "http://example.com";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, urlString);
        URL expected = new URL(urlString);
        Mockito.when(mockConverter.convert(urlString, URL.class)).thenReturn(expected);
        // WHEN
        URL actual = MapConversions.toURL(map, mockConverter);
        // THEN
        Mockito.verify(mockConverter, Mockito.times(1)).convert(urlString, URL.class);
        assertEquals(expected, actual, "The URL returned should be the one supplied by the mock Converter");
    }

    /**
     * When the {@code "URL"} entry is missing or empty, {@code toURL} falls back to
     * {@code fromMap}. With an empty string and no other relevant keys, the
     * fallback conversion yields {@code null}.
     */
    @Test
    void toURL_returnsNullWhenUrlKeyMissingOrEmpty() {
        // GIVEN – map without a URL entry (or with an empty one)
        Map<String, Object> map = new HashMap<>();
        // whitespace only → hasContent == false
        map.put(MapConversions.URL_KEY, "   ");
        // WHEN
        URL result = MapConversions.toURL(map, realConverter);
        // THEN
        assertNull(result, "When the URL key is empty, the conversion should fall back and ultimately return null");
    }

    /* -------------------------------------------------------------
     *  Fallback – map provides components (protocol, host, file)
     * ------------------------------------------------------------- */
    @Test
    void toURL_fallbackBuildsUrlFromComponents() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("protocol", "http");
        map.put("host", "example.com");
        map.put("file", "/index.html");
        URL expected = new URL("http://example.com/index.html");
        // fromMap eventually calls converter.convert(map, URL.class); we mock that.
        when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
        // WHEN
        URL actual = MapConversions.toURL(map, mockConverter);
        // THEN
        verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  URL key present but empty string – fallback should be used.
     * ------------------------------------------------------------- */
    @Test
    void toURL_emptyStringFallsBackToComponents() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // empty → hasContent false
        map.put(MapConversions.URL_KEY, "");
        map.put("protocol", "https");
        map.put("host", "example.org");
        map.put("file", "/home");
        URL expected = new URL("https://example.org/home");
        when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
        // WHEN
        URL actual = MapConversions.toURL(map, mockConverter);
        // THEN
        verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  URL key present but whitespace only – fallback should be used.
     * ------------------------------------------------------------- */
    @Test
    void toURL_whitespaceStringFallsBackToComponents() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // whitespace only
        map.put(MapConversions.URL_KEY, "   ");
        map.put("protocol", "ftp");
        map.put("host", "ftp.example.com");
        map.put("file", "/files");
        URL expected = new URL("ftp://ftp.example.com/files");
        when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
        // WHEN
        URL actual = MapConversions.toURL(map, mockConverter);
        // THEN
        verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  URL key present with null value – fallback should be used.
     * ------------------------------------------------------------- */
    @Test
    void toURL_nullUrlValueFallsBackToComponents() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, null);
        map.put("protocol", "http");
        map.put("host", "null.example");
        map.put("file", "/");
        URL expected = new URL("http://null.example/");
        when(mockConverter.convert(anyMap(), eq(URL.class))).thenReturn(expected);
        // WHEN
        URL actual = MapConversions.toURL(map, mockConverter);
        // THEN
        verify(mockConverter, times(1)).convert(anyMap(), eq(URL.class));
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  URL key present with non‑String value – expect ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_nonStringUrlValueThrowsClassCastException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // not a String
        map.put(MapConversions.URL_KEY, 12345);
        map.put("protocol", "http");
        map.put("host", "example.com");
        map.put("file", "/test");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "A non‑String value for the \"URL\" key should cause a ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Converter throws exception on valid URL string – exception propagates.
     * ------------------------------------------------------------- */
    @Test
    void toURL_converterThrowsExceptionPropagates() {
        // GIVEN
        String urlString = "http://bad.example.com";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, urlString);
        when(mockConverter.convert(urlString, URL.class)).thenThrow(new IllegalArgumentException("bad URL"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(map, mockConverter));
        assertEquals("bad URL", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Converter returns null for a valid URL string – result should be null.
     * ------------------------------------------------------------- */
    @Test
    void toURL_converterReturnsNull() {
        // GIVEN
        String urlString = "http://null.example.com";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, urlString);
        when(mockConverter.convert(urlString, URL.class)).thenReturn(null);
        // WHEN
        URL result = MapConversions.toURL(map, mockConverter);
        // THEN
        assertNull(result, "When the converter returns null, toURL should return null");
    }

    /* -------------------------------------------------------------
     *  from is not a Map – expect ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_fromNotMapThrowsClassCastException() {
        // GIVEN
        List<String> notAMap = List.of("URL", "http://example.com");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(notAMap, mockConverter), "Passing a non‑Map should result in ClassCastException");
    }

    /* -------------------------------------------------------------
     *  from is null – expect NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_fromNullThrowsNullPointerException() {
        // GIVEN
        Map<String, Object> map = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, mockConverter), "A null source map should cause NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Converter argument is null – direct URL path.
     * ------------------------------------------------------------- */
    @Test
    void toURL_nullConverterDirectPathThrowsNullPointerException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, "http://example.com");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, null), "Null converter should cause NullPointerException when URL string is present");
    }

    /* -------------------------------------------------------------
     *  Converter argument is null – fallback path.
     * ------------------------------------------------------------- */
    @Test
    void toURL_nullConverterFallbackThrowsNullPointerException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("protocol", "http");
        map.put("host", "example.com");
        map.put("file", "/index.html");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(map, null), "Null converter should cause NullPointerException during fallback conversion");
    }

    /* -------------------------------------------------------------
     *  Missing required URL components in fallback – expect IllegalArgumentException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_fallbackMissingComponentsThrowsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("protocol", "http");
        map.put("host", "example.com");
        // 'file' component missing
        // The real implementation of fromMap validates required parts and throws.
        // We use a real Converter to avoid interfering with the validation logic.
        // The mock would never be reached because the exception occurs earlier.
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(map, realConverter), "Missing required URL components should cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Component type mismatch in fallback – expect ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_fallbackComponentTypeMismatchThrowsClassCastException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // Integer instead of String
        map.put("protocol", 123);
        map.put("host", "example.com");
        map.put("file", "/test");
        // The mock converter will be called with the map; when it tries to concatenate,
        // a ClassCastException will be thrown inside the test lambda.
        when(mockConverter.convert(anyMap(), eq(URL.class))).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) invocation.getArgument(0);
            // This line mimics the faulty concatenation that triggers the exception.
            // will throw ClassCastException
            String protocol = (String) m.get("protocol");
            return new URL(protocol + "://" + m.get("host") + m.get("file"));
        });
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "A non‑String protocol component should cause ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Converter returns non‑URL object – expect ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    void toURL_converterReturnsNonUrlThrowsClassCastException() {
        // GIVEN
        String urlString = "http://example.com";
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.URL_KEY, urlString);
        // Force a wrong return type via an unchecked cast
        when(mockConverter.convert(urlString, URL.class)).thenReturn((URL) (Object) "not a URL");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(map, mockConverter), "If the converter returns a non‑URL object, a ClassCastException should be thrown");
    }
}