package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Iterator;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    /**
     * Helper that creates a minimal {@link Converter} instance required by the
     * static methods in {@link UriConversions}. The {@link Converter} does not
     * participate in the conversion logic for these tests – it is only passed
     * so that the method signatures are satisfied.
     */
    private static Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_returnsMapContainingUriString() {
        // Arrange
        URI uri = URI.create("http://example.com/path?query=123");
        Converter converter = createDummyConverter();

        // Act
        Map<String, Object> result = UriConversions.toMap(uri, converter);

        // Assert – basic map contract
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the URI_KEY", result.containsKey(URI_KEY));

        // Verify stored value is the string representation of the URI
        Object stored = result.get(URI_KEY);
        assertEquals("Stored value must be the URI's string form",
                uri.toString(), stored);
    }

    @Test
    public void toMap_preservesInsertionOrder() {
        // Arrange
        URI uri = URI.create("https://cedarsoftware.com");
        Converter converter = createDummyConverter();

        // Act
        Map<String, Object> map = UriConversions.toMap(uri, converter);
        // add a second entry after the one inserted by toMap()
        map.put("secondKey", "secondValue");

        // Assert – insertion order: first the URI entry, then the second entry
        Iterator<Map.Entry<String, Object>> iterator = map.entrySet().iterator();

        assertTrue("Map should contain at least one entry", iterator.hasNext());
        Map.Entry<String, Object> first = iterator.next();
        assertEquals("First entry key must be URI_KEY", URI_KEY, first.getKey());

        assertTrue("Map should contain a second entry", iterator.hasNext());
        Map.Entry<String, Object> second = iterator.next();
        assertEquals("Second entry key must be the one we added", "secondKey", second.getKey());

        assertFalse("No more entries expected", iterator.hasNext());
    }

    @Test
    public void toURL_convertsValidHttpUriToUrl() throws Exception {
        // Arrange
        URI uri = URI.create("http://www.google.com/search?q=cedar");
        Converter converter = createDummyConverter();

        // Act
        URL url = UriConversions.toURL(uri, converter);

        // Assert
        assertNotNull("URL conversion should not return null", url);
        assertEquals("URL string must match the original URI string",
                uri.toURL().toString(), url.toString());
    }

    @Test
    public void toURL_throwsIllegalArgumentExceptionWhenUriCannotBeConverted() {
        // Arrange – a URI scheme that URL does not support (e.g., mailto)
        URI uri = URI.create("mailto:someone@example.com");
        Converter converter = createDummyConverter();

        // Act & Assert
        try {
            UriConversions.toURL(uri, converter);
            fail("Expected IllegalArgumentException to be thrown for non‑convertible URI");
        } catch (IllegalArgumentException e) {
            // Verify exception message contains the URI string
            assertTrue("Exception message should mention the input URI",
                    e.getMessage().contains(uri.toString()));
            // Verify the cause is the original exception from URI.toURL()
            assertNotNull("Cause should be present", e.getCause());
            // The cause is typically a MalformedURLException, but we only assert it exists
        }
    }

    @Test(expected = NullPointerException.class)
    public void toMap_nullUri_throwsNullPointerException() {
        // Arrange
        Converter converter = createDummyConverter();

        // Act – this should throw NPE because the method casts null to URI and then dereferences it
        UriConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toURL_nullUri_throwsNullPointerException() {
        // Arrange
        Converter converter = createDummyConverter();

        // Act – this should throw NPE for the same reason as above
        UriConversions.toURL(null, converter);
    }
}
