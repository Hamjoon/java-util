package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.net.URISyntaxException;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UrlConversionsTest {

    // ----------------------------------------------------------------------
    // Helper to obtain a minimal Converter instance (options are not used)
    // ----------------------------------------------------------------------
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // If a different constructor is required, adjust accordingly.
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // toMap() – typical usage
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_NormalUrl() throws Exception {
        Converter converter = createConverter();
        URL url = new URL("http://example.com/path?query=1");

        Map<String, Object> map = UrlConversions.toMap(url, converter);

        assertNotNull("Resulting map must not be null", map);
        // The builder creates a CompactMap; verify it implements Map
        assertTrue("Resulting map should be an instance of CompactMap", map instanceof CompactMap);
        assertThat("Map must contain exactly one entry", map.entrySet(), hasSize(1));
        assertEquals("Map must contain the URL string under the URL_KEY",
                url.toString(),
                map.get(URL_KEY));
    }

    // ----------------------------------------------------------------------
    // toMap() – null input (should throw NPE because of cast)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        Converter converter = createConverter();
        UrlConversions.toMap(null, converter);
    }

    // ----------------------------------------------------------------------
    // toMap() – wrong type (ClassCastException expected)
    // ----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        Converter converter = createConverter();
        // Passing a String instead of a URL forces the internal cast to fail
        UrlConversions.toMap("not a URL", converter);
    }

    // ----------------------------------------------------------------------
    // toURI() – normal conversion
    // ----------------------------------------------------------------------
    @Test
    public void testToURI_NormalUrl() throws Exception {
        Converter converter = createConverter();
        URL url = new URL("https://example.org/resource?id=42");

        URI uri = UrlConversions.toURI(url, converter);

        assertNotNull("Returned URI must not be null", uri);
        assertEquals("URI should be equal to URL.toURI()", url.toURI(), uri);
    }

    // ----------------------------------------------------------------------
    // toURI() – URL that triggers URISyntaxException inside toURI()
    // ----------------------------------------------------------------------
    @Test
    public void testToURI_UriSyntaxExceptionWrapped() throws Exception {
        Converter converter = createConverter();
        // The pipe character is accepted by java.net.URL but illegal in a URI
        URL problematicUrl = new URL("http://example.com/abc|def");

        try {
            UrlConversions.toURI(problematicUrl, converter);
            fail("Expected IllegalArgumentException because URL.toURI() should fail");
        } catch (IllegalArgumentException e) {
            assertThat("Root cause must be URISyntaxException",
                    e.getCause(),
                    instanceOf(URISyntaxException.class));
            assertThat(e.getMessage(),
                    containsString("Unable to convert URL to URI"));
            assertThat(e.getMessage(),
                    containsString(problematicUrl.toString()));
        }
    }

    // ----------------------------------------------------------------------
    // toURI() – null input (should throw NPE because of cast)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToURI_NullInput() {
        Converter converter = createConverter();
        UrlConversions.toURI(null, converter);
    }

    // ----------------------------------------------------------------------
    // toURI() – wrong type (ClassCastException expected)
    // ----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToURI_WrongType() {
        Converter converter = createConverter();
        // Passing a non‑URL forces the internal cast to fail
        UrlConversions.toURI(12345, converter);
    }
}
