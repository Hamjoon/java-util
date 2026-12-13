package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UrlConversionsTest {

    /*** -----------------------------------------------------------------------
     *  List of public (package‑visible) methods in UrlConversions
     * ----------------------------------------------------------------------- ***/
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static URI toURI(Object from, Converter converter)

    /*** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- ***/

    @Test
    public void testToMapReturnsMapWithUrlKey() throws Exception {
        // Arrange
        URL url = new URL("http://example.com/path?query=1");
        Converter converter = new Converter(new ConverterOptions()); // converter is not used

        // Act
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map must be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertThat("Map must contain the URL_KEY entry",
                result, hasEntry(MapConversions.URL_KEY, url.toString()));
    }

    @Test
    public void testToURIConvertsUrlToUri() throws Exception {
        // Arrange
        URL url = new URL("https://www.example.org:8080/test/path?param=value#fragment");
        Converter converter = null; // not used

        // Act
        URI uri = UrlConversions.toURI(url, converter);

        // Assert
        assertNotNull("Returned URI must not be null", uri);
        assertEquals("URI should match the URL string representation", url.toURI(), uri);
    }

    /*** -----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ----------------------------------------------------------------------- ***/

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonUrlObjectThrowsClassCastException() {
        // Arrange
        String notAUrl = "just a string";
        Converter converter = new Converter(new ConverterOptions());

        // Act
        // This should fail when the method attempts to cast the object to URL
        UrlConversions.toMap(notAUrl, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURIWrapsExceptionWhenUrlToUriFails() throws Exception {
        // Arrange
        // URL with characters that cause URL.toURI() to throw URISyntaxException
        URL badUrl = new URL("http://example.com/space in path");
        Converter converter = new Converter(new ConverterOptions());

        // Act
        UrlConversions.toURI(badUrl, converter);
        // Expect IllegalArgumentException due to wrapped URISyntaxException
    }

    @Test
    public void testToURIExceptionContainsOriginalCause() throws Exception {
        // Arrange
        URL badUrl = new URL("http://example.com/space in path");
        Converter converter = new Converter(new ConverterOptions());

        try {
            // Act
            UrlConversions.toURI(badUrl, converter);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // Assert
            assertNotNull("Cause should be present", e.getCause());
            assertThat(e.getCause(), instanceOf(Exception.class));
            assertTrue("Message should contain the original URL",
                    e.getMessage().contains(badUrl.toString()));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURIWithNullUrlWrapsNullPointerException() {
        // Arrange
        URL nullUrl = null;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        UrlConversions.toURI(nullUrl, converter);
        // Null URL leads to NullPointerException which is wrapped in IllegalArgumentException
    }

    @Test
    public void testToMapWithNullUrlWrapsNullPointerException() {
        // Arrange
        URL nullUrl = null;
        Converter converter = new Converter(new ConverterOptions());

        try {
            // Act
            UrlConversions.toMap(nullUrl, converter);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // The method does not catch NPE, so we verify that it propagates
            assertTrue(e.getMessage() == null || e.getMessage().isEmpty());
        }
    }
}
