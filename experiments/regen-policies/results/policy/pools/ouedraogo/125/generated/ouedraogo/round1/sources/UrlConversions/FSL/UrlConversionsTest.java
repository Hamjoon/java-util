package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.Assert.*;

public class UrlConversionsTest {

    // Helper method to create a simple Converter – the implementation is not used by UrlConversions
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_returnsMapWithSingleEntry() throws MalformedURLException {
        URL url = new URL("http://example.com/path?query=123");
        Converter converter = createConverter();

        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // The map should contain exactly one entry
        assertEquals(1, result.size());

        // The key must be the constant URL_KEY and the value must be the URL's string representation
        assertTrue(result.containsKey(URL_KEY));
        assertEquals(url.toString(), result.get(URL_KEY));
    }

    @Test
    public void toMap_preservesInsertionOrderWhenMultipleEntriesAddedLater() throws MalformedURLException {
        // UrlConversions always creates a fresh CompactMap with insertion‑order semantics.
        // We verify that the map reports insertion order by adding a second entry ourselves.
        URL url = new URL("https://cedarsoftware.com");
        Converter converter = createConverter();

        Map<String, Object> result = UrlConversions.toMap(url, converter);
        // Cast back to CompactMap to use its specific methods (allowed because the implementation returns it)
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> compact = (CompactMap<String, Object>) result;

        // Add a second entry
        compact.put("secondKey", "secondValue");

        // Verify the order of keys (insertion order)
        String[] keys = compact.keySet().toArray(new String[0]);
        assertArrayEquals(new String[]{URL_KEY, "secondKey"}, keys);
    }

    @Test(expected = ClassCastException.class)
    public void toMap_withNonUrlThrowsClassCastException() {
        // Passing an object that is not a URL should result in a ClassCastException
        String notAUrl = "not a URL";
        Converter converter = createConverter();

        // The method casts the input to URL; this will fail
        UrlConversions.toMap(notAUrl, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toMap_withNullThrowsNullPointerException() {
        // A null argument causes a NPE when the method attempts to invoke toString()
        Converter converter = createConverter();
        UrlConversions.toMap(null, converter);
    }

    @Test
    public void toURI_successfulConversion() throws Exception {
        URL url = new URL("http://example.org/resource");
        Converter converter = createConverter();

        URI uri = UrlConversions.toURI(url, converter);

        // The resulting URI must be equal to the one produced by URL.toURI()
        assertEquals(url.toURI(), uri);
    }

    @Test
    public void toURI_throwsIllegalArgumentExceptionWhenURISyntaxFails() throws Exception {
        // URL with an illegal character (the pipe '|') is accepted by URL but not by URI
        URL url = new URL("http://example.org/illegal|char");
        Converter converter = createConverter();

        try {
            UrlConversions.toURI(url, converter);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // The cause should be a URISyntaxException
            assertNotNull(e.getCause());
            assertTrue(e.getMessage().contains("Unable to convert URL to URI"));
            assertTrue(e.getCause().getClass().getSimpleName().equals("URISyntaxException"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void toURI_withNullThrowsNullPointerException() {
        // The method dereferences the argument before the try/catch block
        Converter converter = createConverter();
        UrlConversions.toURI(null, converter);
    }

    @Test
    public void toURI_preservesUrlStringWhenConvertedBackToString() throws Exception {
        URL url = new URL("https://cedarsoftware.com:8080/path?param=value#fragment");
        Converter converter = createConverter();

        URI uri = UrlConversions.toURI(url, converter);
        // Converting the URI back to a string should equal the original URL string
        assertEquals(url.toString(), uri.toString());
    }
}
