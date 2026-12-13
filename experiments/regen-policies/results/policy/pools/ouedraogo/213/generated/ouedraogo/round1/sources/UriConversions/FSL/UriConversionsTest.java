package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    // Helper to create a minimal Converter instance – the methods under test do not use it,
    // but the signature requires it.
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // -------------------------------------------------------------------------
    // toMap tests
    // -------------------------------------------------------------------------

    @Test
    public void testToMapCreatesLinkedHashMapWithSingleEntry() {
        URI uri = URI.create("http://example.com/path?query=1");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        // Verify type
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);

        // Verify single entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify key and value
        assertTrue("Map should contain the URI key", result.containsKey(URI_KEY));
        assertEquals("Map value should be the URI string", uri.toString(), result.get(URI_KEY));
    }

    @Test
    public void testToMapHandlesVariousUriForms() {
        String[] uriStrings = {
                "file:/tmp/test.txt",
                "urn:example:animal:ferret:nose",
                "ftp://user:pass@host:21/dir/file.txt",
                "http://localhost:8080/",
                "https://example.org/resource#section"
        };

        for (String s : uriStrings) {
            URI uri = URI.create(s);
            Map<String, Object> map = UriConversions.toMap(uri, dummyConverter());
            assertEquals("URI string must be stored unchanged", s, map.get(URI_KEY));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInputThrowsNPE() {
        // Casting null to URI yields null; the method then calls uri.toString() which throws NPE.
        UriConversions.toMap(null, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toURL tests
    // -------------------------------------------------------------------------

    @Test
    public void testToURLConvertsHierarchicalUriToUrl() throws Exception {
        URI uri = new URI("http", "user:pass@example.com:8080", "/path/resource", "query=val", "frag");
        URL url = UriConversions.toURL(uri, dummyConverter());

        // The URL produced should be equivalent to the original URI's string representation
        assertEquals("URL string should match URI string", uri.toString(), url.toString());

        // Verify URL components
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
        assertEquals(8080, url.getPort());
        assertEquals("/path/resource", url.getPath());
        assertEquals("query=val", url.getQuery());
    }

    @Test
    public void testToURLWithSimpleHttpUri() throws Exception {
        URI uri = URI.create("http://example.com");
        URL url = UriConversions.toURL(uri, dummyConverter());
        assertEquals("http://example.com", url.toString());
    }

    @Test
    public void testToURLInvalidSchemeProducesIllegalArgumentException() {
        // "mailto:" URIs cannot be converted to a URL via URI.toURL()
        URI uri = URI.create("mailto:user@example.com");

        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException to be thrown for non‑hierarchical URI");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a MalformedURLException (or subclass)
            assertNotNull("Cause should not be null", e.getCause());
            assertTrue("Cause should be a MalformedURLException",
                    e.getCause() instanceof java.net.MalformedURLException);
            assertTrue("Exception message should contain the original URI",
                    e.getMessage().contains(uri.toString()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToURLNullInputThrowsNPE() {
        // Null URI leads to NPE when uri.toURL() is invoked.
        UriConversions.toURL(null, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // Additional edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testToMapDoesNotExposeOriginalUriObject() {
        URI uri = URI.create("http://example.com");
        Map<String, Object> map = UriConversions.toMap(uri, dummyConverter());

        // The stored value is a String, not the original URI instance
        Object value = map.get(URI_KEY);
        assertTrue("Stored value should be a String", value instanceof String);
        assertNotSame("Stored value should not be the original URI object", uri, value);
    }

    @Test
    public void testToURLPreservesPercentEncoding() throws Exception {
        // URI with percent‑encoded characters
        URI uri = new URI("http", null, "/path with spaces/", null);
        URL url = UriConversions.toURL(uri, dummyConverter());

        // The URL string should contain the encoded space (%20)
        assertEquals("http:/path%20with%20spaces/", url.toString());
    }
}
