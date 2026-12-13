package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UrlConversionsTest {

    /** Helper to create a simple {@link Converter} instance. */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor according to the API contract.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_returnsLinkedHashMapWithUrlKeyAndStringValue() throws Exception {
        // Arrange
        URL url = new URL("https://example.com/path?query=123");
        Converter converter = newConverter();

        // Act
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert – the map must be a LinkedHashMap (preserves order) and contain exactly one entry.
        assertThat(result, instanceOf(LinkedHashMap.class));
        assertThat(result.size(), is(1));
        assertThat(result, hasKey(MapConversions.URL_KEY));
        assertThat(result.get(MapConversions.URL_KEY), is((Object) url.toString()));
    }

    @Test
    public void toMap_preservesInsertionOrderWhenAdditionalEntriesAddedLater() throws Exception {
        // This test demonstrates that the map returned is a LinkedHashMap,
        // i.e., insertion order is maintained.  We add a second entry after the call
        // and verify the ordering.

        // Arrange
        URL url = new URL("http://localhost/");
        Converter converter = newConverter();

        // Act
        Map<String, Object> map = UrlConversions.toMap(url, converter);
        // Cast to LinkedHashMap to be able to inspect order directly.
        LinkedHashMap<String, Object> linked = (LinkedHashMap<String, Object>) map;
        linked.put("extra", "value");

        // Assert – the first entry must be the URL entry.
        String firstKey = linked.keySet().iterator().next();
        assertThat(firstKey, is(MapConversions.URL_KEY));
        assertThat(linked.get(firstKey), is((Object) url.toString()));
    }

    @Test
    public void toURI_returnsCorrectUriForValidUrl() throws Exception {
        // Arrange
        URL url = new URL("https://user:pass@example.com:8080/some/path?query=abc#frag");
        Converter converter = newConverter();

        // Act
        URI uri = UrlConversions.toURI(url, converter);

        // Assert – the URI produced must be equal to url.toURI()
        assertEquals(url.toURI(), uri);
        // Additional sanity checks
        assertThat(uri.getScheme(), is("https"));
        assertThat(uri.getUserInfo(), is("user:pass"));
        assertThat(uri.getHost(), is("example.com"));
        assertThat(uri.getPort(), is(8080));
        assertThat(uri.getPath(), is("/some/path"));
        assertThat(uri.getQuery(), is("query=abc"));
        assertThat(uri.getFragment(), is("frag"));
    }

    @Test
    public void toURI_throwsIllegalArgumentExceptionWhenUrlCannotBeConvertedToUri() throws Exception {
        // Some URLs are syntactically accepted by java.net.URL but illegal for java.net.URI.
        // The classic example is a URL that contains an illegal character such as a space
        // in the path component when constructed via the multi‑argument constructor.
        // The URL constructor does **not** reject the space, however URL.toURI() will
        // throw a URISyntaxException, which the conversion code wraps in an
        // IllegalArgumentException.

        // Arrange – create a URL with a space in the path using the 4‑arg constructor.
        URL urlWithSpace = new URL("http", "example.com", -1, "/path with space");
        Converter converter = newConverter();

        // Act & Assert
        try {
            UrlConversions.toURI(urlWithSpace, converter);
            fail("Expected IllegalArgumentException because URL contains illegal characters for URI");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException (or at least an Exception)
            assertNotNull(e.getCause());
            assertThat(e.getMessage(), containsString("Unable to convert URL to URI"));
            assertThat(e.getMessage(), containsString(urlWithSpace.toString()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullInputThrowsNullPointerException() {
        // The implementation casts the input directly to URL, so a null value triggers NPE.
        Converter converter = newConverter();
        UrlConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toURI_nullInputThrowsNullPointerException() {
        // Same reasoning as toMap – a null argument results in NPE before any custom handling.
        Converter converter = newConverter();
        UrlConversions.toURI(null, converter);
    }
}
