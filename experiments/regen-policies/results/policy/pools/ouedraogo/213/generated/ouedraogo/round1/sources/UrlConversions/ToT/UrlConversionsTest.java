package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.net.URI;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link UrlConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical successful conversions for both {@code toMap} and {@code toURI}.</li>
 *   <li>Edge cases such as {@code null} input.</li>
 *   <li>Error scenarios – passing an object that is not a {@code URL}
 *       (expecting {@code ClassCastException}) and the resulting {@code NullPointerException}
 *       when the source value itself is {@code null}.</li>
 * </ul>
 *
 * The {@code Converter} argument is required by the API but not used by the
 * implementation; a minimal instance is supplied for completeness.
 */
public class UrlConversionsTest {

    /** Minimal {@code Converter} instance – the implementation under test does not use it. */
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /** A well‑formed URL used in the happy‑path tests. */
    private static final URL VALID_URL = createUrl("http://example.com/path?query=1#frag");

    /** Helper that wraps {@link URL#URL(String)} and rethrows any {@link java.net.MalformedURLException}
     * as an unchecked exception – this keeps the test code concise. */
    private static URL createUrl(String spec) {
        try {
            return new URL(spec);
        } catch (Exception e) {
            throw new RuntimeException("Invalid test URL: " + spec, e);
        }
    }

    /* ----------------------------------------------------------------------
     * toMap(...) tests
     * ---------------------------------------------------------------------- */

    @Test
    public void expertA_toMapTypical() {
        // Typical use – a valid URL should be turned into a map with a single entry.
        Map<String, Object> result = UrlConversions.toMap(VALID_URL, CONVERTER);

        assertThat("Result map should contain exactly one entry", result, aMapWithSize(1));
        assertThat("Key must be the constant defined in MapConversions",
                result, hasKey(MapConversions.URL_KEY));
        assertEquals("Value must be the URL's string representation",
                VALID_URL.toString(),
                result.get(MapConversions.URL_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void expertB_toMapNullInput() {
        // Passing null as the source should result in a NPE (the method dereferences the cast value).
        UrlConversions.toMap(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void expertC_toMapWrongType() {
        // The method blindly casts the input to URL – a non‑URL triggers ClassCastException.
        UrlConversions.toMap("not a URL", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toURI(...) tests
     * ---------------------------------------------------------------------- */

    @Test
    public void expertA_toURITypical() {
        // A normal URL should be converted to an equivalent URI.
        URI uri = UrlConversions.toURI(VALID_URL, CONVERTER);
        assertEquals("URI should match URL#toURI()", VALID_URL.toURI(), uri);
    }

    @Test(expected = NullPointerException.class)
    public void expertB_toURINullInput() {
        // Null source leads to NPE when the casted value is dereferenced.
        UrlConversions.toURI(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void expertC_toURIWrongType() {
        // Non‑URL input results in a ClassCastException before any conversion logic runs.
        UrlConversions.toURI(12345, CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * Additional sanity check – ensure that an URL that cannot be turned into a URI
     * is wrapped in IllegalArgumentException.  This situation is rare because the
     * URL constructor validates the syntax, but we can provoke it by using a URL
     * containing an illegal character in the path that the URL class accepts yet
     * URI conversion rejects (e.g., a backslash).
     * ---------------------------------------------------------------------- */

    @Test
    public void expertA_toURIIllegalCharacterWrapped() {
        // Backslash is accepted by URL but not by URI conversion.
        URL trickyUrl = createUrl("http://example.com/abc\\def");
        try {
            UrlConversions.toURI(trickyUrl, CONVERTER);
            fail("Expected IllegalArgumentException because URL#toURI() should fail");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to convert URL to URI"));
            assertThat(e.getCause(), instanceOf(Exception.class));
        }
    }
}
