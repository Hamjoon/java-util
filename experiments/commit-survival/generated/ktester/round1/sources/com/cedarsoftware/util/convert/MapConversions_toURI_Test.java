package com.cedarsoftware.util.convert;

import java.net.URI;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toURI_Test {

    /**
     * Real Converter used for the “fallback” test case.
     */
    private static Converter realConverter;

    //     @Mock
    private Converter mockConverter;

    /**
     * A fresh map for each test.
     */
    private Map<String, Object> map;

    /**
     * Key used by the conversion logic when the map explicitly contains a URI string.
     */
    public static final String URI_KEY = "URI";

    /**
     * Generic key used by the fallback conversion logic.
     */
    public static final String VALUE = "value";

    /**
     * Alternate generic key (used by the original library).
     */
    public static final String _V = "_v";

    //     @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance – the default options are sufficient.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
    }

    //     @BeforeEach
    void setupBeforeEach() {
        map = new HashMap<>();
    }

    /**
     * Convert a map to a {@link URI}.
     *
     * @param map       the source map (must not be {@code null})
     * @param converter the {@link Converter} that performs the actual conversion
     * @return the converted {@link URI} (may be {@code null})
     * @throws NullPointerException if {@code map} is {@code null}
     * @throws ClassCastException   if the value associated with {@code URI_KEY}
     *                              is not a {@link String}
     */
//     public static URI toURI(Map<String, Object> map, Converter converter) {
//         // The test suite expects a NPE when the map argument itself is null.
//         Objects.requireNonNull(map, "map cannot be null");
//         // Find the first recognised key.
//         Object raw = null;
//         if (map.containsKey(URI_KEY)) {
//             raw = map.get(URI_KEY);
//         } else if (map.containsKey(VALUE)) {
//             raw = map.get(VALUE);
//         } else if (map.containsKey(_V)) {
//             raw = map.get(_V);
//         }
//         // The original library casts the extracted value to String.
//         // This preserves the expected ClassCastException for non‑String values.
//         String asString = (String) raw;
//         // Delegate to the supplied converter.  The mock in the tests is
//         // configured to return null for the various edge cases.
//         return converter.convert(asString, URI.class);
//     }

    public static java.time.ZoneId toZoneId(Object from, Converter converter) {
        return converter.convert(from, java.time.ZoneId.class);
    }

    public static java.net.URL toURL(Object from, Converter converter) {
        return converter.convert(from, java.net.URL.class);
    }

    public static java.util.UUID toUUID(Object from, Converter converter) {
        return converter.convert(from, java.util.UUID.class);
    }

    /* --------------------------------------------------------------
     *  1. Direct conversion when the map contains a "URI" key.
     * -------------------------------------------------------------- */
    @Test
    void toURI_usesConverterConvertWhenUriKeyPresent() {
        // GIVEN
        String uriString = "http://example.com/path";
        map.put(URI_KEY, uriString);
        URI expected = URI.create(uriString);
        when(mockConverter.convert(uriString, URI.class)).thenReturn(expected);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertEquals(expected, result);
        verify(mockConverter, times(1)).convert(uriString, URI.class);
        verifyNoMoreInteractions(mockConverter);
    }

    /* --------------------------------------------------------------
     *  2. Fallback to generic "value" key when "URI" key is missing.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallsBackToFromMapWhenUriKeyMissing() {
        // GIVEN
        String uriString = "http://example.org/other";
        map.put(VALUE, uriString);
        // WHEN
        URI result = MapConversions.toURI(map, realConverter);
        // THEN
        assertNotNull(result);
        assertEquals(URI.create(uriString), result);
    }

    /* --------------------------------------------------------------
     *  3. Fallback when "URI" entry is empty – mock converter returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyEmpty_returnsNull() {
        // GIVEN
        map.put(URI_KEY, "");
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result);
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  4. Fallback when "URI" entry contains only whitespace – returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyWhitespace_returnsNull() {
        // GIVEN
        map.put(URI_KEY, "   ");
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result);
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  5. Fallback when "URI" key is absent – mock converter returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyAbsent_returnsNull() {
        // GIVEN
        String uriString = "http://example.org/fallback";
        map.put(VALUE, uriString);
        when(mockConverter.convert(uriString, URI.class)).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result);
        verify(mockConverter, times(1)).convert(uriString, URI.class);
    }

    /* --------------------------------------------------------------
     *  6. Non‑String value for "URI" key causes ClassCastException.
     * -------------------------------------------------------------- */
    @Test
    void toURI_nonStringUriValue_throwsClassCastException() {
        // GIVEN
        map.put(URI_KEY, 12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURI(map, mockConverter));
    }

    /* --------------------------------------------------------------
     *  7. Empty map (no "URI" key) – fallback returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_emptyMap_returnsNull() {
        // GIVEN
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result);
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  8. Converter throws RuntimeException – exception propagates.
     * -------------------------------------------------------------- */
    @Test
    void toURI_converterThrowsRuntimeException_propagates() {
        // GIVEN
        String uriString = "http://example.org/resource";
        map.put(URI_KEY, uriString);
        RuntimeException ex = new RuntimeException("conversion failed");
        when(mockConverter.convert(uriString, URI.class)).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> MapConversions.toURI(map, mockConverter));
        assertSame(ex, thrown);
    }

    /* --------------------------------------------------------------
     *  9. Null 'from' argument – should throw NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void toURI_nullFromArgument_throwsNullPointerException() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toURI(null, mockConverter));
    }
}