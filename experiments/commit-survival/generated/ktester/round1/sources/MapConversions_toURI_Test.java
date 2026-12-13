package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toURI_Test {

    /**
     * Real Converter used for the “fallback” test case.
     */
    private static Converter realConverter;

    /**
     * Mocked Converter used for the “direct URI” test case.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A fresh map for each test.
     */
    private Map<String, Object> map;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance – the default options are sufficient.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new HashMap<>();
    }

    /**
     * When the source map contains a non‑empty {@code "URI"} entry,
     * {@code MapConversions.toURI} must delegate to {@link Converter#convert(Object, Class)}.
     */
    @Test
    void toURI_usesConverterConvertWhenUriKeyPresent() {
        // GIVEN
        String uriString = "http://example.com/path";
        map.put(MapConversions.URI_KEY, uriString);
        URI expected = URI.create(uriString);
        when(mockConverter.convert(uriString, URI.class)).thenReturn(expected);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertEquals(expected, result, "Returned URI should be the one provided by the mock Converter");
        // Verify that the mock was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(uriString, URI.class);
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * When the source map does **not** contain a {@code "URI"} entry (or it is empty),
     * {@code MapConversions.toURI} falls back to the generic {@code fromMap} logic.
     * The generic logic treats the {@code "value"} key as the source for conversion.
     */
    @Test
    void toURI_fallsBackToFromMapWhenUriKeyMissing() {
        // GIVEN
        String uriString = "http://example.org/other";
        // No "URI" key – use the generic "value" key that {@code fromMap} recognises.
        map.put(MapConversions.VALUE, uriString);
        // WHEN
        URI result = MapConversions.toURI(map, realConverter);
        // THEN
        assertNotNull(result, "Resulting URI should not be null");
        assertEquals(URI.create(uriString), result, "Result should be a URI created from the 'value' entry");
    }

    /* --------------------------------------------------------------
     *  3. Fallback when "URI" entry is empty – mock converter returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyEmpty_returnsNull() {
        // GIVEN
        // empty string -> hasContent == false
        map.put(MapConversions.URI_KEY, "");
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result, "Result should be null because fallback conversion returned null");
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  4. Fallback when "URI" entry contains only whitespace – returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyWhitespace_returnsNull() {
        // GIVEN
        // whitespace only
        map.put(MapConversions.URI_KEY, "   ");
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result, "Result should be null because whitespace string has no content");
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  5. Fallback when "URI" key is absent – mock converter returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_fallbackWhenUriKeyAbsent_returnsNull() {
        // GIVEN
        String uriString = "http://example.org/fallback";
        // fromMap looks for "value"
        map.put(MapConversions.VALUE, uriString);
        when(mockConverter.convert(uriString, URI.class)).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result, "Result should be null because mock converter returned null");
        verify(mockConverter, times(1)).convert(uriString, URI.class);
    }

    /* --------------------------------------------------------------
     *  6. Non‑String value for "URI" key causes ClassCastException.
     * -------------------------------------------------------------- */
    @Test
    void toURI_nonStringUriValue_throwsClassCastException() {
        // GIVEN
        // Integer, not String
        map.put(MapConversions.URI_KEY, 12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toURI(map, mockConverter), "Casting a non‑String URI value should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  7. Empty map (no "URI" key) – fallback returns null.
     * -------------------------------------------------------------- */
    @Test
    void toURI_emptyMap_returnsNull() {
        // GIVEN
        // map is already empty
        when(mockConverter.convert(any(), eq(URI.class))).thenReturn(null);
        // WHEN
        URI result = MapConversions.toURI(map, mockConverter);
        // THEN
        assertNull(result, "Result should be null because map is empty and fallback conversion returns null");
        verify(mockConverter, times(1)).convert(any(), eq(URI.class));
    }

    /* --------------------------------------------------------------
     *  8. Converter throws RuntimeException – exception propagates.
     * -------------------------------------------------------------- */
    @Test
    void toURI_converterThrowsRuntimeException_propagates() {
        // GIVEN
        String uriString = "http://example.org/resource";
        map.put(MapConversions.URI_KEY, uriString);
        RuntimeException ex = new RuntimeException("conversion failed");
        when(mockConverter.convert(uriString, URI.class)).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> MapConversions.toURI(map, mockConverter), "RuntimeException from the converter should propagate");
        assertSame(ex, thrown, "The thrown exception should be the same instance as the mock's exception");
    }

    /* --------------------------------------------------------------
     *  9. Null 'from' argument – should throw NullPointerException
     *      during the cast to Map.
     * -------------------------------------------------------------- */
    @Test
    void toURI_nullFromArgument_throwsNullPointerException() {
        // GIVEN
        // from is null
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toURI(null, mockConverter), "Passing null as the source map should result in NullPointerException");
    }
}
