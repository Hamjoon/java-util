package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toURI_41_SBTest {

    @Test
    public void testToURI() throws Exception {
        // -------------------------------------------------
        // 1. Positive path – map contains a non‑empty URI string
        // -------------------------------------------------
        // mock a Converter that will be asked to convert the string to a URI
        Converter mockConverter = mock(Converter.class);
        URI expectedUri = new URI("http://example.com");
        // when the converter is asked to convert the string, return the expected URI
        when(mockConverter.convert(eq("http://example.com"), eq(URI.class))).thenReturn(expectedUri);

        // build the input map – the key name is defined in MapConversions
        Map<String, Object> mapWithUri = new CompactMap<>();
        mapWithUri.put(MapConversions.URI_KEY, "http://example.com");

        // invoke the method under test
        URI actual = MapConversions.toURI(mapWithUri, mockConverter);

        // verify the result and that the converter was used exactly once
        assertEquals("The returned URI should be the one supplied by the mock converter", expectedUri, actual);
        verify(mockConverter, times(1)).convert(eq("http://example.com"), eq(URI.class));

        // -------------------------------------------------
        // 2. Fallback path – map does NOT contain a usable URI string
        // -------------------------------------------------
        // reset interactions on the mock to isolate the second scenario
        reset(mockConverter);

        // map with an empty URI string – this triggers the fallback logic inside MapConversions
        Map<String, Object> mapWithoutUri = new CompactMap<>();
        mapWithoutUri.put(MapConversions.URI_KEY, "");   // empty string should trigger the fallback

        // the fallback logic still calls the converter (with the empty string);
        // we stub that call to return null so the test can verify the final result
        when(mockConverter.convert(eq(""), eq(URI.class))).thenReturn(null);

        // invoke the method again
        URI fallbackResult = MapConversions.toURI(mapWithoutUri, mockConverter);

        // In the current implementation, when the URI string is empty the method delegates to
        // fromMap which, given the lack of other URI components, returns null.
        assertNull("When the URI string is empty the conversion should fall back and return null", fallbackResult);

        // verify that the converter was called exactly once with the empty string
        verify(mockConverter, times(1)).convert(eq(""), eq(URI.class));
    }
}
