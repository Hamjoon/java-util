package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversionsTest {

    /**
     * Verify that {@code UriConversions.toMap} creates a map containing a single entry
     * with the key {@link MapConversions#URI_KEY} and the string representation of the URI.
     */
    @Test
    public void testToMapTypical() {
        // arrange
        URI uri = URI.create("https://www.example.com/path?query=1");
        Converter dummyConverter = new Converter(new ConverterOptions()); // not used by the method

        // act
        Map result = UriConversions.toMap(uri, dummyConverter);

        // assert
        assertNotNull("Result map must not be null", result);
        // the concrete implementation should be a CompactMap (insertion‑order map)
        assertTrue("Result map should be an instance of CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the URI key", result.containsKey(MapConversions.URI_KEY));
        assertEquals("Stored value must be the URI string", uri.toString(), result.get(MapConversions.URI_KEY));
    }

    /**
     * Verify that {@code UriConversions.toMap} throws a {@link NullPointerException}
     * when the source object is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        Converter dummyConverter = new Converter(new ConverterOptions());
        UriConversions.toMap(null, dummyConverter);
    }

    /**
     * Verify that {@code UriConversions.toMap} throws a {@link ClassCastException}
     * when the source object is not a {@link URI}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        Converter dummyConverter = new Converter(new ConverterOptions());
        UriConversions.toMap("not a uri", dummyConverter);
    }

    /**
     * Verify that {@code UriConversions.toURL} correctly converts a well‑formed {@link URI}
     * into a {@link URL}.
     */
    @Test
    public void testToURLTypical() throws Exception {
        // arrange
        URI uri = new URI("http://www.example.com/index.html");
        Converter dummyConverter = new Converter(new ConverterOptions());

        // act
        URL url = UriConversions.toURL(uri, dummyConverter);

        // assert
        assertNotNull("Result URL must not be null", url);
        assertEquals("URL string must match the original URI string", uri.toURL(), url);
    }

    /**
     * Verify that {@code UriConversions.toURL} wraps a conversion failure
     * (e.g., unsupported scheme) in an {@link IllegalArgumentException}
     * and preserves the original cause.
     */
    @Test
    public void testToURLUnsupportedScheme() {
        // arrange: a URI with a scheme that cannot be turned into a URL (mailto)
        URI uri = URI.create("mailto:someone@example.com");
        Converter dummyConverter = new Converter(new ConverterOptions());

        // act / assert
        try {
            UriConversions.toURL(uri, dummyConverter);
            fail("Expected IllegalArgumentException to be thrown for unsupported scheme");
        } catch (IllegalArgumentException ex) {
            assertThat("Exception message must mention conversion failure",
                    ex.getMessage(), Matchers.containsString("Unable to convert URI to URL"));
            assertThat("Cause should be a MalformedURLException or similar",
                    ex.getCause(), Matchers.instanceOf(Exception.class));
        }
    }

    /**
     * Verify that {@code UriConversions.toURL} throws a {@link NullPointerException}
     * when the source object is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToURLNullInput() {
        Converter dummyConverter = new Converter(new ConverterOptions());
        UriConversions.toURL(null, dummyConverter);
    }

    /**
     * Verify that {@code UriConversions.toURL} throws a {@link ClassCastException}
     * when the source object is not a {@link URI}.
     */
    @Test(expected = ClassCastException.class)
    public void testToURLWrongType() {
        Converter dummyConverter = new Converter(new ConverterOptions());
        UriConversions.toURL("not a uri", dummyConverter);
    }
}
