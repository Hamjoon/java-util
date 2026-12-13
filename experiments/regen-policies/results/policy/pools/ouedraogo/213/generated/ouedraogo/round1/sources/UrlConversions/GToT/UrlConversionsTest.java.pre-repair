package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UrlConversionsTest {

    /** -----------------------------------------------------------------------
     *  Tests for UrlConversions.toMap(Object, Converter)
     *  ---------------------------------------------------------------------*/

    @Test
    public void toMap_BasicConversion_ReturnsMapWithUrlString() throws MalformedURLException {
        URL url = new URL("http://example.com/path?query=123");
        // the method does not use the Converter, null is acceptable
        Map<String, Object> result = UrlConversions.toMap(url, null);

        assertNotNull("Result map must not be null", result);
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Map must contain the URL_KEY",
                result.containsKey(MapConversions.URL_KEY));
        assertEquals("Stored URL string must match original URL",
                url.toString(),
                result.get(MapConversions.URL_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullInput_ThrowsNullPointerException() {
        // Cast of null to URL yields null; subsequent call to toString() throws NPE
        UrlConversions.toMap(null, null);
    }

    /** -----------------------------------------------------------------------
     *  Tests for UrlConversions.toURI(Object, Converter)
     *  ---------------------------------------------------------------------*/

    @Test
    public void toURI_BasicConversion_ReturnsCorrectURI() throws Exception {
        URL url = new URL("https://www.example.org/some/path?param=value#fragment");
        URI uri = UrlConversions.toURI(url, null);

        assertNotNull("Resulting URI must not be null", uri);
        assertEquals("Scheme must be preserved", "https", uri.getScheme());
        assertEquals("Host must be preserved", "www.example.org", uri.getHost());
        assertEquals("Path must be preserved", "/some/path", uri.getPath());
        assertEquals("Query must be preserved", "param=value", uri.getQuery());
        assertEquals("Fragment must be preserved", "fragment", uri.getFragment());
    }

    @Test(expected = NullPointerException.class)
    public void toURI_NullInput_ThrowsNullPointerException() {
        // Same reasoning as toMap: a null URL leads to NPE before the try/catch
        UrlConversions.toURI(null, null);
    }

    @Test
    public void toURI_MalformedUrlForURI_ThrowsIllegalArgumentExceptionWithCause() throws Exception {
        // URL with a space is legal for URL constructor but illegal for URI conversion
        URL url = new URL("http://example.com/space here");

        try {
            UrlConversions.toURI(url, null);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException (or any Exception) and that the
            // message contains the original URL text.
            assertThat(e.getMessage(), containsString("Unable to convert URL to URI"));
            assertThat(e.getMessage(), containsString(url.toString()));
            assertNotNull("Cause must be present", e.getCause());
            // The exact type of the cause is URISyntaxException, but we only rely on
            // it being an Exception as per the production code.
        }
    }

    @Test
    public void toURI_UrlWithUnsupportedCharacters_ThrowsIllegalArgumentException() throws Exception {
        // URL that will cause url.toURI() to fail because of illegal characters
        // Using a backspace character (\b) which is not allowed in a URI.
        URL url = new URL("http://example.com/illegal\bchar");

        try {
            UrlConversions.toURI(url, null);
            fail("Expected IllegalArgumentException due to illegal characters in URL");
        } catch (IllegalArgumentException e) {
            assertNotNull("Cause should be present", e.getCause());
            assertThat(e.getCause().getMessage(), containsString("Illegal character"));
        }
    }
}
