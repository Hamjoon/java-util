package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toURL_39_STest {

    @Test
    public void testToURLFromMap() throws Exception {
        // a mock Converter – MapConversions should not need it for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // Build a map that represents a URL: protocol, host and file (path + query)
        Map<String, Object> urlMap = new HashMap<>();
        urlMap.put("protocol", "http");
        urlMap.put("host", "example.com");
        urlMap.put("file", "/path?query=1");

        URL result = MapConversions.toURL(urlMap, mockConverter);
        assertEquals(new URL("http://example.com/path?query=1"), result);
    }

    @Test
    public void testToURLNullInput() {
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull(MapConversions.toURL(null, mockConverter));
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToURLUnsupportedType() {
        Converter mockConverter = Mockito.mock(Converter.class);
        try {
            MapConversions.toURL(Integer.valueOf(5), mockConverter);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToURLFromFileAndURI() throws Exception {
        // Even though the primary contract of MapConversions.toURL is to handle a Map,
        // the implementation also supports File and URI objects. These cases are
        // exercised here to ensure they still work without triggering the Map cast.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a File to URL
        File file = new File("test.txt");
        URL fromFile = MapConversions.toURL(file, mockConverter);
        assertEquals(file.toURI().toURL(), fromFile);

        // 2. Convert a URI to URL
        URI uri = new URI("http://example.org");
        URL fromUri = MapConversions.toURL(uri, mockConverter);
        assertEquals(uri.toURL(), fromUri);

        Mockito.verifyNoInteractions(mockConverter);
    }
}
