package com.cedarsoftware.util.convert;
import com.cedarsoftware.util.CompactMap;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.net.URI;
import java.net.URISyntaxException;

import java.util.Map;

/**
 * Unit tests for {@link UrlConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal conversion of {@code URL} → {@code Map} and {@code URL} → {@code URI}</li>
 *   <li>Edge‑cases such as {@code null} inputs and wrong source types</li>
 *   <li>Exception handling when {@code URL.toURI()} fails</li>
 * </ul>
 *
 * No mocking is used – real {@link URL}, {@link URI} and {@link CompactMap}
 * instances are created, as required by the task description.
 */
public class UrlConversionsTest {

    /** A minimal {@link Converter} instance – the methods under test do not use it. */
    private final Converter dummyConverter = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------------- */
    /* toMap() tests */
    /* --------------------------------------------------------------------- */

    @Test
    public void toMap_returnsMapContainingUrlString() throws Exception {
        URL url = new URL("http://example.com/path?query=123");
        Map<String, Object> result = UrlConversions.toMap(url, dummyConverter);

        // The implementation uses CompactMap.builder().insertionOrder()
        assertThat(result, instanceOf(CompactMap.class));
        assertThat(result.size(), is(1));
        assertThat(result, hasKey(MapConversions.URL_KEY));
        assertThat(result.get(MapConversions.URL_KEY), is((Object) url.toString()));
    }

    @Test
    public void toMap_nullInput_throwsNullPointerException() {
        try {
            UrlConversions.toMap(null, dummyConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void toMap_wrongType_throwsClassCastException() {
        try {
            UrlConversions.toMap("not a URL", dummyConverter);
            fail("Expected ClassCastException when input is not a URL");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    /* --------------------------------------------------------------------- */
    /* toURI() tests */
    /* --------------------------------------------------------------------- */

    @Test
    public void toURI_convertsUrlToUriSuccessfully() throws Exception {
        URL url = new URL("https://www.example.org/foo/bar?x=1");
        URI uri = UrlConversions.toURI(url, dummyConverter);

        // URL.toString() and URI.create(String) use the same lexical form
        assertThat(uri, is(URI.create(url.toString())));
    }

    @Test
    public void toURI_urlWithIllegalChars_throwsIllegalArgumentException() throws Exception {
        // The pipe character is legal in a URL but illegal in a URI, causing toURI() to fail.
        URL url = new URL("http://example.com/abc|def");

        try {
            UrlConversions.toURI(url, dummyConverter);
            fail("Expected IllegalArgumentException because URL cannot be turned into a URI");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException and that the message contains useful info.
            assertThat(e.getCause(), instanceOf(URISyntaxException.class));
            assertThat(e.getMessage(), containsString("Unable to convert URL to URI"));
            assertThat(e.getMessage(), containsString(url.toString()));
        }
    }

    @Test
    public void toURI_nullInput_throwsNullPointerException() {
        try {
            UrlConversions.toURI(null, dummyConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void toURI_wrongType_throwsClassCastException() {
        try {
            UrlConversions.toURI(Integer.valueOf(42), dummyConverter);
            fail("Expected ClassCastException when input is not a URL");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
