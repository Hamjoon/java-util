package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.net.URISyntaxException;
import java.util.Map;

import static org.junit.Assert.*;

public class UrlConversionsTest {

    /** Helper to create a simple Converter instance. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapCreatesCorrectMap() throws Exception {
        URL url = new URL("http://example.com/path?query=1");
        Converter converter = newConverter();

        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Verify the map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify the map contains exactly one entry with the correct key and value
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the URL_KEY", result.containsKey(MapConversions.URL_KEY));
        assertEquals("Stored URL string should match the URL's toString()", url.toString(),
                result.get(MapConversions.URL_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullUrlThrowsNPE() {
        Converter converter = newConverter();
        UrlConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidObjectThrowsClassCastException() {
        Converter converter = newConverter();
        // Passing a String instead of a URL should trigger a ClassCastException
        UrlConversions.toMap("not a URL", converter);
    }

    @Test
    public void testToURIValidConversion() throws Exception {
        URL url = new URL("https://www.example.org/resource?id=123");
        Converter converter = newConverter();

        URI uri = UrlConversions.toURI(url, converter);

        // The URI should be equal to the one produced by URL.toURI()
        assertEquals("URI should match URL.toURI()", url.toURI(), uri);
    }

    @Test
    public void testToURIHandlesSpecialCharacters() throws Exception {
        // URL that contains characters which are legal in a URL but need encoding in a URI
        URL url = new URL("http://example.com/space%20in%20path");
        Converter converter = newConverter();

        URI uri = UrlConversions.toURI(url, converter);
        assertEquals("URI string should be correctly encoded", "http://example.com/space%20in%20path", uri.toString());
    }

    @Test
    public void testToURIThrowsIllegalArgumentExceptionWhenURISyntaxFails() throws Exception {
        // This URL is syntactically valid for URL but will cause URISyntaxException when converting to URI
        URL url = new URL("http://example.com/|invalid|");
        Converter converter = newConverter();

        try {
            UrlConversions.toURI(url, converter);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException
            assertTrue("Cause should be URISyntaxException", e.getCause() instanceof URISyntaxException);
            // Verify that the exception message contains the original URL string
            assertTrue("Exception message should contain the URL",
                    e.getMessage().contains(url.toString()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToURIWithNullUrlThrowsNPE() {
        Converter converter = newConverter();
        UrlConversions.toURI(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToURIWithInvalidObjectThrowsClassCastException() {
        Converter converter = newConverter();
        // Passing a non-URL object should result in a ClassCastException during casting
        UrlConversions.toURI("not a URL", converter);
    }
}
