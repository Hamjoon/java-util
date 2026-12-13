package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.net.URL;

import static org.junit.Assert.*;

public class MapConversions_toURL_39_STest {

    @Test
    public void testToURL() throws Exception {
        // a mock Converter – MapConversions should not need it for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a String to URL
        String urlString = "http://example.com/path?query=1";
        URL fromString = MapConversions.toURL(urlString, mockConverter);
        assertEquals(new URL(urlString), fromString);

        // 2. Pass a URL instance – should be returned unchanged (same reference)
        URL originalUrl = new URL("https://secure.com");
        URL fromUrl = MapConversions.toURL(originalUrl, mockConverter);
        assertSame(originalUrl, fromUrl);

        // 3. Convert a File to URL
        File file = new File("test.txt");
        URL fromFile = MapConversions.toURL(file, mockConverter);
        assertEquals(file.toURI().toURL(), fromFile);

        // 4. Convert a URI to URL
        URI uri = new URI("http://example.org");
        URL fromUri = MapConversions.toURL(uri, mockConverter);
        assertEquals(uri.toURL(), fromUri);

        // 5. Null input should yield null
        assertNull(MapConversions.toURL(null, mockConverter));

        // 6. Unsupported type should throw IllegalArgumentException
        try {
            MapConversions.toURL(Integer.valueOf(5), mockConverter);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
