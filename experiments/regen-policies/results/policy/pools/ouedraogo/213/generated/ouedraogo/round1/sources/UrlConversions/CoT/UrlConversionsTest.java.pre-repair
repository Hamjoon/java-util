package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UrlConversionsTest {

    /**
     * List of public (package‑private static) methods in {@link UrlConversions}:
     * <pre>
     * static Map<String,Object> toMap(Object from, Converter converter)
     * static URI               toURI(Object from, Converter converter)
     * </pre>
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testToMapBasicConversion() throws Exception {
        URL url = new URL("https://example.com/path?query=123");
        // Converter is not used inside the method; a simple instance is sufficient.
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = UrlConversions.toMap(url, converter);

        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must contain the URL key", result.containsKey(MapConversions.URL_KEY));
        assertEquals("URL string must be stored correctly",
                url.toString(),
                result.get(MapConversions.URL_KEY));
    }

    @Test
    public void testToURIBasicConversion() throws Exception {
        URL url = new URL("http://www.google.com/search?q=java");
        Converter converter = new Converter(new ConverterOptions());

        URI uri = UrlConversions.toURI(url, converter);

        assertNotNull("Returned URI must not be null", uri);
        assertEquals("URI should match the URL's string representation",
                url.toURI(),
                uri);
    }

    /* -------------------------------------------------
     *  Edge‑case / exception handling tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullUrl() {
        Converter converter = new Converter(new ConverterOptions());
        // The method casts the object to URL and then calls toString().
        // Passing null should cause a NullPointerException.
        UrlConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToURIWithNullUrl() {
        Converter converter = new Converter(new ConverterOptions());
        UrlConversions.toURI(null, converter);
    }

    @Test
    public void testToURIWithUrlThatCannotBeConvertedToURI() throws Exception {
        // The '|' character is accepted by java.net.URL but illegal in a URI.
        URL url = new URL("http://example.com/invalid|char");
        Converter converter = new Converter(new ConverterOptions());

        try {
            UrlConversions.toURI(url, converter);
            fail("Expected IllegalArgumentException because URL cannot be converted to URI");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException (wrapped inside IllegalArgumentException)
            assertNotNull("Cause must be present", e.getCause());
            assertTrue("Cause should be a URISyntaxException",
                    e.getCause().getClass().getSimpleName().equals("URISyntaxException"));
            assertTrue("Exception message should contain the original URL",
                    e.getMessage().contains(url.toString()));
        }
    }

    @Test
    public void testToMapIgnoresConverterArgument() throws Exception {
        URL url = new URL("https://test.com/");
        // Pass a null converter – the method does not use it.
        Map<String, Object> result = UrlConversions.toMap(url, null);
        assertEquals("URL string must still be stored correctly when converter is null",
                url.toString(),
                result.get(MapConversions.URL_KEY));
    }

    @Test
    public void testToURIIgnoresConverterArgument() throws Exception {
        URL url = new URL("https://test.com/");
        // Pass a null converter – the method does not use it.
        URI uri = UrlConversions.toURI(url, null);
        assertEquals("URI should match the URL's URI representation even when converter is null",
                url.toURI(),
                uri);
    }

    @Test
    public void testToMapPreservesInsertionOrder() throws Exception {
        // The implementation uses LinkedHashMap, which preserves insertion order.
        // Since we only put one entry, we can assert that the map size is exactly 1
        // and that its iterator returns the URL entry first.
        URL url = new URL("https://ordered.com/");
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map = UrlConversions.toMap(url, converter);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // Verify order by checking the first key from the entry set iterator.
        String firstKey = map.entrySet().iterator().next().getKey();
        assertEquals("The first (and only) key must be the URL key constant",
                MapConversions.URL_KEY,
                firstKey);
    }
}
