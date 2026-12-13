package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URL;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link UriConversions}.
 *
 * <p>Each public static method is exercised with:
 * <ul>
 *   <li>Typical (happy‑path) inputs.</li>
 *   <li>Edge cases such as {@code null} or wrong object types.</li>
 *   <li>Failure scenarios that trigger the explicit {@code IllegalArgumentException}
 *       wrapper in {@code toURL}.</li>
 * </ul>
 *
 * <p>Only the classes, constructors and methods listed in the provided source
 * and dependency signatures are used – no additional libraries or mocking.</p>
 */
public class UriConversionsTest {

    // A minimal, valid Converter instance – required by the signatures but not used by the methods.
    private final Converter converter = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------
     *  Tests for UriConversions.toMap(Object, Converter)
     * -------------------------------------------------------------- */

    @Test
    public void toMap_WithValidUri_ReturnsMapContainingStringRepresentation() throws Exception {
        URI uri = new URI("http://example.com/some/path?query=123");
        Map<String, Object> result = UriConversions.toMap(uri, converter);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertThat("Map must contain the expected key",
                result, hasKey(MapConversions.URI_KEY));
        assertEquals("Stored value must be the URI's string form",
                uri.toString(), result.get(MapConversions.URI_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_WithNullInput_ThrowsNullPointerException() {
        UriConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WithNonUriObject_ThrowsClassCastException() {
        UriConversions.toMap("I am not a URI", converter);
    }

    /* --------------------------------------------------------------
     *  Tests for UriConversions.toURL(Object, Converter)
     * -------------------------------------------------------------- */

    @Test
    public void toURL_WithValidUri_ReturnsCorrespondingUrl() throws Exception {
        URI uri = new URI("https://www.example.org/");
        URL url = UriConversions.toURL(uri, converter);

        assertNotNull("Returned URL must not be null", url);
        assertEquals("URL must match the one created directly from the URI string",
                new URL(uri.toString()), url);
    }

    @Test
    public void toURL_WithUriMissingScheme_ThrowsIllegalArgumentException() throws Exception {
        // A URI without a scheme cannot be turned into a URL; UriConversions should wrap the error.
        URI uri = new URI("/relative/path");

        try {
            UriConversions.toURL(uri, converter);
            fail("Expected IllegalArgumentException because the URI cannot be converted to a URL");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should mention conversion failure",
                    e.getMessage(), containsString("Unable to convert URI to URL"));
            assertThat("Cause should be the original exception from URI.toURL()",
                    e.getCause(), notNullValue());
        }
    }

    @Test(expected = NullPointerException.class)
    public void toURL_WithNullInput_ThrowsNullPointerException() {
        UriConversions.toURL(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toURL_WithNonUriObject_ThrowsClassCastException() {
        UriConversions.toURL("Not a URI", converter);
    }
}
