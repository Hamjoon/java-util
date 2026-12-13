package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.Assert.*;

public class UrlConversionsTest {

    /**
     * Helper creates a minimal Converter instance required by the API.
     */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    // Tests for UrlConversions.toMap(Object, Converter)
    // -----------------------------------------------------------------------

    @Test
    public void toMap_basicConversion_returnsMapWithUrlString() throws Exception {
        URL url = new URL("http://example.com/path?query=123");
        Converter converter = createConverter();

        Map<String, Object> result = UrlConversions.toMap(url, converter);

        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must contain the URL key", result.containsKey(URL_KEY));
        assertEquals("Map value must be URL string", url.toString(), result.get(URL_KEY));
    }

    @Test
    public void toMap_nullConverter_isHandledGracefully() throws Exception {
        URL url = new URL("https://cedarsoftware.com/");
        // Converter argument is not used inside the method – passing null must not cause NPE
        Map<String, Object> result = UrlConversions.toMap(url, null);

        assertNotNull("Result map must not be null when converter is null", result);
        assertEquals("Map must still contain the URL string", url.toString(), result.get(URL_KEY));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_nonUrlObject_throwsClassCastException() {
        // Passing an object that is not a URL should cause a ClassCastException
        String notAUrl = "http://not-a-url";
        Converter converter = createConverter();

        UrlConversions.toMap(notAUrl, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullUrl_throwsNullPointerException() {
        // The method casts the argument to URL and then calls toString(); null will cause NPE
        Converter converter = createConverter();
        UrlConversions.toMap(null, converter);
    }

    // -----------------------------------------------------------------------
    // Tests for UrlConversions.toURI(Object, Converter)
    // -----------------------------------------------------------------------

    @Test
    public void toURI_basicConversion_returnsCorrectURI() throws Exception {
        URL url = new URL("http://example.org/test?param=value");
        Converter converter = createConverter();

        URI uri = UrlConversions.toURI(url, converter);

        assertNotNull("URI must not be null", uri);
        assertEquals("URI string must match URL string", url.toURI(), uri);
    }

    @Test
    public void toURI_nullConverter_isHandledGracefully() throws Exception {
        URL url = new URL("https://cedarsoftware.com/");
        // Converter argument is ignored – null should be fine
        URI uri = UrlConversions.toURI(url, null);
        assertEquals("URI must equal URL's URI representation", url.toURI(), uri);
    }

    @Test
    public void toURI_nullUrl_throwsIllegalArgumentExceptionWrappingNPE() {
        Converter converter = createConverter();
        try {
            UrlConversions.toURI(null, converter);
            fail("Expected IllegalArgumentException when URL argument is null");
        } catch (IllegalArgumentException e) {
            assertTrue("Cause should be NullPointerException", e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void toURI_malformedUrl_causesIllegalArgumentExceptionWrappingURISyntaxException() throws Exception {
        // URL that is syntactically valid but its toURI() throws URISyntaxException due to illegal characters
        URL url = new URL("http://example.com/invalid|char");
        Converter converter = createConverter();

        try {
            UrlConversions.toURI(url, converter);
            fail("Expected IllegalArgumentException due to URISyntaxException");
        } catch (IllegalArgumentException e) {
            assertTrue("Cause should be URISyntaxException", e.getCause() instanceof java.net.URISyntaxException);
            assertTrue(e.getMessage().contains("Unable to convert URL to URI"));
        }
    }

    @Test(expected = ClassCastException.class)
    public void toURI_nonUrlObject_throwsClassCastException() {
        String notAUrl = "http://not-a-url";
        Converter converter = createConverter();

        UrlConversions.toURI(notAUrl, converter);
    }
}
