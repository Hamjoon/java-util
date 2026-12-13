package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    // ----------------------------------------------------------------------
    // toMap tests
    // ----------------------------------------------------------------------

    @Test
    public void toMap_withSimpleHttpUri_returnsMapWithStringValue() {
        URI uri = URI.create("http://example.com/path?query=1");
        Map result = UriConversions.toMap(uri, null);

        // The concrete type should be CompactLinkedMap
        assertTrue("Result map should be instance of CompactLinkedMap", result instanceof CompactLinkedMap);

        // The map must contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant from MapConversions
        assertTrue("Map must contain the URI_KEY", result.containsKey(URI_KEY));

        // The stored value must be the string representation of the URI
        assertEquals("Stored URI string must match uri.toString()", uri.toString(), result.get(URI_KEY));
    }

    @Test
    public void toMap_withEmptyStringUri_returnsMapWithEmptyString() {
        URI emptyUri = URI.create("");
        Map result = UriConversions.toMap(emptyUri, null);

        assertEquals("Map should contain one entry", 1, result.size());
        assertEquals("Value for empty URI should be empty string", "", result.get(URI_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_withNullInput_throwsNullPointerException() {
        // The method casts the input to URI without a null‑check, so a NPE is expected.
        UriConversions.toMap(null, null);
    }

    @Test
    public void toMap_preservesSpecialCharactersInUriString() {
        URI specialUri = URI.create("https://example.com/space%20and%20%25percent?param=äöü");
        Map result = UriConversions.toMap(specialUri, null);

        assertEquals("The stored string must be exactly the URI's toString()", specialUri.toString(),
                result.get(URI_KEY));
    }

    // ----------------------------------------------------------------------
    // toURL tests
    // ----------------------------------------------------------------------

    @Test
    public void toURL_withValidHierarchicalUri_returnsCorrespondingUrl() {
        URI uri = URI.create("https://www.example.org:8080/test/path?query=123#frag");
        URL url = UriConversions.toURL(uri, null);

        assertNotNull("URL should not be null for a valid hierarchical URI", url);
        assertEquals("Protocol should be https", "https", url.getProtocol());
        assertEquals("Host should match", "www.example.org", url.getHost());
        assertEquals("Port should match", 8080, url.getPort());
        assertEquals("Path should match", "/test/path", url.getPath());
        assertEquals("Query should match", "query=123", url.getQuery());
        assertEquals("Ref (fragment) should match", "frag", url.getRef());
    }

    @Test
    public void toURL_withFileSchemeUri_returnsFileUrl() throws Exception {
        // A file URI is hierarchical and always convertible to a URL
        URI fileUri = new URI("file", "/tmp/test.txt", null);
        URL url = UriConversions.toURL(fileUri, null);

        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        // The path part of the URL should start with the same characters as the URI path
        assertTrue("URL path should contain the file name", url.getPath().endsWith("/tmp/test.txt"));
    }

    @Test
    public void toURL_withRelativeUri_throwsIllegalArgumentException() {
        URI relativeUri = URI.create("relative/path/without/scheme");
        try {
            UriConversions.toURL(relativeUri, null);
            fail("Expected IllegalArgumentException because the URI is not absolute");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the original URI string
            assertTrue("Exception message should contain the original URI",
                    e.getMessage().contains(relativeUri.toString()));
            // The cause should be a MalformedURLException
            assertNotNull("Cause should not be null", e.getCause());
            assertEquals("Cause should be a MalformedURLException",
                    java.net.MalformedURLException.class, e.getCause().getClass());
        }
    }

    @Test(expected = NullPointerException.class)
    public void toURL_withNullInput_throwsNullPointerException() {
        // The method casts the input to URI without checking for null.
        UriConversions.toURL(null, null);
    }
}
