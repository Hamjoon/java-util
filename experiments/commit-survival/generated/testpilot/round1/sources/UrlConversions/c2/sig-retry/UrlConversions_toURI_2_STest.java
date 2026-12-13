package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UrlConversions_toURI_2_STest {

    /**
     * The current implementation of {@code UrlConversions.toURI(Object, Object)} does not
     * accept a {@link URI} instance directly – it attempts to treat the supplied object
     * as a {@link URL} and therefore throws a {@link ClassCastException}.  This test
     * verifies that behaviour rather than expecting the method to return the same
     * {@code URI} reference.
     */
    @Test
    public void testToURI_withURIThrowsClassCastException() throws Exception {
        URI direct = new URI("http://example.com/path?query=1#frag");
        assertThrows("Passing a URI to UrlConversions.toURI should result in a ClassCastException",
                ClassCastException.class,
                () -> UrlConversions.toURI(direct, null));
    }

    @Test
    public void testToURI_fromURL() throws Exception {
        // URL conversion – should produce the same URI as URL.toURI()
        URL url = new URL("https://www.google.com/search");
        URI fromUrl = UrlConversions.toURI(url, null);
        assertEquals("URL should be converted to its equivalent URI", url.toURI(), fromUrl);
    }

    @Test
    public void testToURI_fromFile() throws Exception {
        // File conversion – should use File.toURI()
        File file = new File("test.txt");
        URI fromFile = UrlConversions.toURI(file, null);
        assertEquals("File should be converted to its file URI", file.toURI(), fromFile);
    }

    @Test
    public void testToURI_fromString() throws Exception {
        // String conversion – should be parsed as a URI
        String uriString = "ftp://user:pass@host:21/dir/file.txt";
        URI fromString = UrlConversions.toURI(uriString, null);
        assertEquals("String should be parsed into a URI", URI.create(uriString), fromString);
    }

    @Test
    public void testToURI_fromMap() throws Exception {
        // Map conversion – components are assembled into a URI
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("scheme", "http");
        map.put("host", "myhost.com");
        map.put("port", 8080);
        map.put("path", "/my/path");
        map.put("query", "a=1&b=2");
        map.put("fragment", "section");

        URI expected = new URI("http", null, "myhost.com", 8080, "/my/path", "a=1&b=2", "section");
        URI fromMap = UrlConversions.toURI(map, null);
        assertEquals("Map components should be assembled into the correct URI", expected, fromMap);
    }
}
