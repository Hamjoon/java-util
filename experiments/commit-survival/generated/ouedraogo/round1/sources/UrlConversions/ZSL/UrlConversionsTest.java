package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.net.URISyntaxException;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UrlConversionsTest {

    /** Helper to create a minimal Converter instance – the UrlConversions methods do not use it. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verifies that {@code toMap} creates a map containing a single entry whose key is
     * {@link MapConversions#URL_KEY} and whose value is the string representation of the URL.
     * Also checks that the concrete map implementation is {@link CompactLinkedMap}.
     */
    @Test
    public void testToMapProducesCorrectMap() throws Exception {
        // Arrange
        URL url = new URL("http://example.com/path?query=123");
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be instance of CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key is defined in MapConversions.URL_KEY
        String expectedKey = MapConversions.URL_KEY;
        assertTrue("Map must contain the URL_KEY", result.containsKey(expectedKey));
        assertEquals("Map value must be URL's toString()", url.toString(), result.get(expectedKey));
    }

    /**
     * Tests that {@code toURI} returns a proper {@link URI} instance that is equal to the
     * result of {@code URL#toURI()} for a well‑formed URL.
     */
    @Test
    public void testToURISuccessfulConversion() throws Exception {
        // Arrange
        URL url = new URL("https://sub.domain.com:8080/segment1/segment2?param=value#fragment");
        Converter converter = createConverter();

        // Act
        URI uri = UrlConversions.toURI(url, converter);

        // Assert
        assertNotNull("Converted URI must not be null", uri);
        assertEquals("URI should match URL#toURI()", url.toURI(), uri);
    }

    /**
     * Ensures that {@code toURI} wraps any {@link URISyntaxException} thrown by {@code URL#toURI()}
     * into an {@link IllegalArgumentException} with the expected message and cause.
     * The selected URL contains a pipe character ('|'), which is legal for {@link URL}
     * but illegal for {@link URI}, causing the conversion to fail.
     */
    @Test
    public void testToURIThrowsIllegalArgumentExceptionOnBadUrl() throws Exception {
        // Arrange
        URL badUrl = new URL("http://example.com/illegal|path");
        Converter converter = createConverter();

        // Act & Assert
        try {
            UrlConversions.toURI(badUrl, converter);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException ex) {
            // Verify the message contains the expected prefix
            assertThat(ex.getMessage(), startsWith("Unable to convert URL to URI, input URL:"));
            // Verify the cause is a URISyntaxException
            assertThat(ex.getCause(), instanceOf(URISyntaxException.class));
            // The cause message should mention the illegal character
            assertThat(ex.getCause().getMessage(), containsString("|"));
        }
    }

    /**
     * Verifies that passing {@code null} as the source object results in a {@link NullPointerException}
     * (the method casts the argument to {@link URL} without a null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullInputThrowsNullPointerException() {
        // Arrange
        Converter converter = createConverter();

        // Act
        UrlConversions.toMap(null, converter);
    }

    /**
     * Verifies that passing {@code null} as the source object to {@code toURI} also results in a
     * {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToURINullInputThrowsNullPointerException() {
        // Arrange
        Converter converter = createConverter();

        // Act
        UrlConversions.toURI(null, converter);
    }
}
