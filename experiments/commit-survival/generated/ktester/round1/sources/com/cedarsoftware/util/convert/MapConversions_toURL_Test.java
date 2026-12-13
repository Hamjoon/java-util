package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toURL_Test {

    @Mock
    private Converter // mock supplied by MockitoExtension
    converter;

    /**
     * When the source map contains a non‑empty {@code "URL"} entry,
     * {@code MapConversions.toURL} must delegate to {@link Converter#convert}
     * and return the value supplied by the converter.
     */
    @Test
    void toURL_WithUrlString_DelegatesToConverterAndReturnsResult() throws Exception {
        String urlString = "http://example.com";
        URL expectedUrl = new URL(urlString);
        Map<String, Object> source = new HashMap<>();
        source.put("URL", urlString);
        when(converter.convert(urlString, URL.class)).thenReturn(expectedUrl);
        URL actual = MapConversions.toURL(source, converter);
        assertEquals(expectedUrl, actual);
        verify(converter, times(1)).convert(urlString, URL.class);
    }

    /**
     * When the source map does not contain a {@code "URL"} entry (or the entry is empty),
     * {@code MapConversions.toURL} must not call {@link Converter#convert}.
     * The method falls back to the private {@code fromMap} logic; for a map that does
     * not contain the required keys this logic returns {@code null}.
     */
    @Test
    void toURL_WithoutUrlKey_DoesNotCallConverterAndReturnsNull() {
        // given
        // empty map – no "URL" key
        Map<String, Object> source = new HashMap<>();
        // when
        URL result = MapConversions.toURL(source, converter);
        // then
        assertNull(result, "Result should be null when no URL key is present");
        verifyNoInteractions(converter);
    }

    /**
     * When the {@code "URL"} entry exists but is an empty/blank string,
     * {@code StringUtilities.hasContent} evaluates to {@code false},
     * causing the method to take the same path as when the key is missing.
     */
    @Test
    void toURL_WithEmptyUrlString_DoesNotCallConverterAndReturnsNull() {
        // given
        Map<String, Object> source = new HashMap<>();
        // blank string
        source.put("URL", "   ");
        // when
        URL result = MapConversions.toURL(source, converter);
        // then
        assertNull(result, "Result should be null when URL string is blank");
        verifyNoInteractions(converter);
    }

    @Test
    void toURL_WithValidUrlString_DelegatesAndReturnsResult_ExplicitCase() throws Exception {
        String urlString = "http://example.com/path?query=1";
        URL expected = new URL(urlString);
        Map<String, Object> source = new HashMap<>();
        source.put("URL", urlString);
        when(converter.convert(urlString, URL.class)).thenReturn(expected);
        URL actual = MapConversions.toURL(source, converter);
        assertEquals(expected, actual);
        verify(converter, times(1)).convert(urlString, URL.class);
    }

    @Test
    void toURL_FallbackWhenUrlKeyMissing_ReturnsNull() {
        // JSON group "Fallback when URL string missing or empty" – missing key
        Map<String, Object> source = new HashMap<>();
        source.put("someKey", "someValue");
        URL result = MapConversions.toURL(source, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void toURL_FallbackWhenUrlStringEmpty_ReturnsNull() {
        // JSON group – empty string
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "");
        URL result = MapConversions.toURL(source, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void toURL_FallbackWhenUrlStringWhitespace_ReturnsNull() {
        // JSON group – whitespace only
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "   ");
        URL result = MapConversions.toURL(source, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void toURL_NonMapInput_ThrowsClassCastException() {
        Object notAMap = "I am not a map";
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(notAMap, converter));
    }

    @Test
    void toURL_NullMapInput_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(null, converter));
    }

    @Test
    void toURL_ConverterThrowsRuntimeException_Propagates() {
        String urlString = "http://example.com/exception";
        Map<String, Object> source = new HashMap<>();
        source.put("URL", urlString);
        when(converter.convert(urlString, URL.class)).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toURL(source, converter));
        assertEquals("boom", ex.getMessage());
        verify(converter, times(1)).convert(urlString, URL.class);
    }

    @Test
    void toURL_NonStringUrlValue_ThrowsClassCastException() {
        Map<String, Object> source = new HashMap<>();
        // Integer instead of String
        source.put("URL", 12345);
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(source, converter));
    }

    @Test
    void toURL_NullConverter_WithUrlString_ThrowsNullPointerException() {
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "http://example.com");
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(source, null));
    }

    @Test
    void toURL_NullConverter_WithoutUrlKey_ThrowsNullPointerException() {
        // JSON group "Null converter causes NullPointerException" – fallback path
        Map<String, Object> source = new HashMap<>();
        source.put("someKey", "someValue");
        assertThrows(NullPointerException.class, () -> MapConversions.toURL(source, null), "Null converter should cause NPE during fallback (fromMap)");
    }

    @Test
    void toURL_ConverterReturnsWrongType_ThrowsClassCastException() {
        String urlString = "http://example.com";
        Map<String, Object> source = new HashMap<>();
        source.put("URL", urlString);
        // Return a value that is NOT a URL – the cast will fail inside toURL
        when(converter.convert(urlString, URL.class)).thenAnswer(invocation -> (URL) (Object) "I am not a URL");
        assertThrows(ClassCastException.class, () -> MapConversions.toURL(source, converter));
        verify(converter, times(1)).convert(urlString, URL.class);
    }

    /**
     * When the source map does not contain a {@code "URL"} entry (or the entry is empty),
     * {@code MapConversions.toURL} throws {@link IllegalArgumentException}
     * because the underlying conversion logic requires one of the recognised keys.
     */
    @Test
    void toURL_WithoutUrlKey_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
    }

    /**
     * When the {@code "URL"} entry exists but is an empty/blank string,
     * the conversion logic still attempts to use the {@link Converter},
     * which we stub to return {@code null}.
     */
    @Test
    void toURL_WithEmptyUrlString_DelegatesAndReturnsNull() throws Exception {
        // given
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "   ");
        when(converter.convert("   ", URL.class)).thenReturn(null);
        // when
        URL result = MapConversions.toURL(source, converter);
        // then
        assertNull(result, "Result should be null when converter returns null for blank string");
        verify(converter, times(1)).convert("   ", URL.class);
    }

    @Test
    void toURL_FallbackWhenUrlKeyMissing_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        source.put("someKey", "someValue");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
    }

    @Test
    void toURL_FallbackWhenUrlStringEmpty_DelegatesAndReturnsNull() throws Exception {
        // JSON group – empty string
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "");
        when(converter.convert("", URL.class)).thenReturn(null);
        URL result = MapConversions.toURL(source, converter);
        assertNull(result);
        verify(converter, times(1)).convert("", URL.class);
    }

    @Test
    void toURL_FallbackWhenUrlStringWhitespace_DelegatesAndReturnsNull() throws Exception {
        // JSON group – whitespace only
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "   ");
        when(converter.convert("   ", URL.class)).thenReturn(null);
        URL result = MapConversions.toURL(source, converter);
        assertNull(result);
        verify(converter, times(1)).convert("   ", URL.class);
    }

    @Test
    void toURL_NullConverter_WithoutUrlKey_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        source.put("someKey", "someValue");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, null));
    }

    @Test
    void toURL_ConverterThrowsIllegalArgumentException_Propagates() {
        String badUrl = "ht!tp://bad_url";
        Map<String, Object> source = new HashMap<>();
        source.put("URL", badUrl);
        when(converter.convert(badUrl, URL.class)).thenThrow(new IllegalArgumentException("bad url"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
        assertEquals("bad url", ex.getMessage());
        verify(converter, times(1)).convert(badUrl, URL.class);
    }

    @Test
    void toURL_WithEmptyUrlString_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "   ");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
    }

    @Test
    void toURL_FallbackWhenUrlStringEmpty_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
    }

    @Test
    void toURL_FallbackWhenUrlStringWhitespace_ThrowsIllegalArgumentException() {
        Map<String, Object> source = new HashMap<>();
        source.put("URL", "   ");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toURL(source, converter));
    }
}
