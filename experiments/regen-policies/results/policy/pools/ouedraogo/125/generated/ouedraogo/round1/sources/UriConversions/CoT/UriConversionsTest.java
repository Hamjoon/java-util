package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UriConversionsTest {

    /* -------------------------------------------------
     *  List of accessible methods in UriConversions
     * -------------------------------------------------
     *
     * 1. static Map toMap(Object from, Converter converter)
     *    - Converts a java.net.URI instance into a Map containing a single entry:
     *      key = MapConversions.URI_KEY, value = uri.toString()
     *
     * 2. static URL toURL(Object from, Converter converter)
     *    - Converts a java.net.URI instance into a java.net.URL.
     *      If the underlying URI cannot be turned into a URL, an
     *      IllegalArgumentException wrapping the original exception is thrown.
     *
     * Both methods are package‑private static, therefore the test class is placed
     * in the same package (`com.cedarsoftware.util.convert`) so they are directly
     * accessible.
     */

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToMapBasic() throws Exception {
        URI uri = new URI("http://example.com/path?query=1");
        // `converter` is not used inside the method; passing null is acceptable.
        Map result = UriConversions.toMap(uri, null);

        // The map must contain exactly one entry with key MapConversions.URI_KEY
        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        Object key = MapConversions.URI_KEY;
        assertTrue("Map should contain the URI_KEY", result.containsKey(key));
        assertEquals("Stored value should be the URI string", uri.toString(), result.get(key));
    }

    @Test
    public void testToURLBasic() throws Exception {
        URI uri = new URI("https://www.example.org/index.html");
        URL url = UriConversions.toURL(uri, null);

        assertNotNull("Converted URL should not be null", url);
        assertEquals("URL should match the original URI", uri.toURL(), url);
    }

    // -------------------------------------------------------------------------
    //  Edge‑case / exception handling tests for toMap
    // -------------------------------------------------------------------------

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonUriObject() {
        // Passing a String where a URI is expected triggers a ClassCastException
        UriConversions.toMap("not a uri", null);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFrom() {
        // `null` cast to URI yields null; the subsequent call to uri.toString()
        // throws NullPointerException.
        UriConversions.toMap(null, null);
    }

    // -------------------------------------------------------------------------
    //  Edge‑case / exception handling tests for toURL
    // -------------------------------------------------------------------------

    @Test
    public void testToURLWithUnsupportedScheme() {
        // "mailto:" scheme cannot be converted to a URL; URI.toURL() throws
        // MalformedURLException which should be wrapped in IllegalArgumentException.
        URI mailto = URI.create("mailto:someone@example.com");
        try {
            UriConversions.toURL(mailto, null);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a MalformedURLException (or any Exception)
            assertNotNull("Cause should be present", e.getCause());
            assertThat(e.getMessage(), containsString("Unable to convert URI to URL"));
            assertThat(e.getMessage(), containsString(mailto.toString()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToURLWithNullFrom() {
        // Same reasoning as toMap: null cast leads to NPE when uri.toURL() is invoked.
        UriConversions.toURL(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToURLWithNonUriObject() {
        // Passing an incompatible type results in a ClassCastException before any
        // conversion logic is executed.
        UriConversions.toURL(12345, null);
    }

    // -------------------------------------------------------------------------
    //  Additional sanity checks (ordering, mutability, etc.)
    // -------------------------------------------------------------------------

    @Test
    public void testToMapReturnsCompactMapImplementation() {
        URI uri = URI.create("http://test.com");
        Map result = UriConversions.toMap(uri, null);
        // The returned map should be an instance of CompactMap (builder creates that)
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
    }

    @Test
    public void testToMapIsInsertionOrdered() {
        // CompactMap.builder().insertionOrder() guarantees iteration order.
        // With a single entry, we just verify that iteration yields the expected key/value.
        URI uri = URI.create("http://order.test");
        Map<String, Object> map = UriConversions.toMap(uri, null);
        String firstKey = map.keySet().iterator().next();
        assertEquals("The only key should be URI_KEY", MapConversions.URI_KEY, firstKey);
        assertEquals("Value should match URI string", uri.toString(), map.get(firstKey));
    }
}
