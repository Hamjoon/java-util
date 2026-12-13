package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link UriConversions#toURL(Object, Converter)}.
 */
public class UriConversions_toURL_2_STest {

    @Test
    public void testToURL() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that should never be invoked for the
        // supported source types used in this test.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Convert a simple String URL.
        // --------------------------------------------------------------------
        String urlString = "http://example.com/path?query=1";
        URL resultFromString = UriConversions.toURL(urlString, mockConverter);
        assertEquals(new URL(urlString), resultFromString);
        // Verify the mock was not used.
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. Convert a java.net.URI instance.
        // --------------------------------------------------------------------
        URI uri = new URI("https://sub.example.org:8443/secure");
        URL resultFromUri = UriConversions.toURL(uri, mockConverter);
        assertEquals(uri.toURL(), resultFromUri);
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 3. Convert a java.io.File instance (file:/ URL).
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("uriTest", ".txt");
        tempFile.deleteOnExit();
        URL resultFromFile = UriConversions.toURL(tempFile, mockConverter);
        assertEquals(tempFile.toURI().toURL(), resultFromFile);
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 4. Convert a Map representation of a URL.
        //    The map must contain at least "protocol" and "host". Optional keys
        //    include "port", "path", "query", and "fragment".
        // --------------------------------------------------------------------
        Map<String, Object> urlMap = new HashMap<>();
        urlMap.put("protocol", "http");
        urlMap.put("host", "map.example.com");
        urlMap.put("port", 8080);
        urlMap.put("path", "/mapPath");
        urlMap.put("query", "a=1&b=2");
        URL expectedFromMap = new URL("http://map.example.com:8080/mapPath?a=1&b=2");
        URL resultFromMap = UriConversions.toURL(urlMap, mockConverter);
        assertEquals(expectedFromMap, resultFromMap);
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 5. Verify that an unsupported type results in an IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            UriConversions.toURL(Integer.valueOf(42), mockConverter);
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException ex) {
            // Expected exception – optionally assert the message contains the type name.
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString("Integer"));
        }
    }
}
