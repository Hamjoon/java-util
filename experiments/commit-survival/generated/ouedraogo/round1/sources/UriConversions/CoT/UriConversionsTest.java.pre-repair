package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.Assert.*;

public class UriConversionsTest {

    /*** ----------------------------------------------------------------------
     *  List of public (package‑visible) methods in UriConversions
     * ---------------------------------------------------------------------- ***/
    // static Map toMap(Object from, Converter converter)
    // static URL toURL(Object from, Converter converter)

    /*** ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testToMap_WithValidUri_ReturnsMapContainingUriString() {
        // Arrange
        URI uri = URI.create("http://example.com/test?param=1");
        // Converter is not used inside the method – passing null is acceptable
        Converter dummyConverter = null;

        // Act
        Map result = UriConversions.toMap(uri, dummyConverter);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the URI_KEY", result.containsKey(URI_KEY));
        assertEquals("Stored URI string must match the original URI",
                uri.toString(), result.get(URI_KEY));
    }

    @Test
    public void testToURL_WithValidUri_ReturnsCorrespondingUrl() throws Exception {
        // Arrange
        URI uri = new URI("https://www.example.org:8080/path/resource?query=abc#frag");
        Converter dummyConverter = null;

        // Act
        URL url = UriConversions.toURL(uri, dummyConverter);

        // Assert
        assertNotNull("Returned URL must not be null", url);
        assertEquals("URL string representation must match the URI's URL form",
                uri.toURL().toString(), url.toString());
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests for toMap
     * ---------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput_ThrowsNullPointerException() {
        // Arrange
        Object nullObj = null;
        Converter dummyConverter = null;

        // Act
        UriConversions.toMap(nullObj, dummyConverter);

        // Exception is expected – no further assertions
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NonUriInput_ThrowsClassCastException() {
        // Arrange
        String notAUri = "just a plain string";
        Converter dummyConverter = null;

        // Act
        UriConversions.toMap(notAUri, dummyConverter);

        // Exception is expected – no further assertions
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests for toURL
     * ---------------------------------------------------------------------- ***/

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_NullInput_ThrowsIllegalArgumentException() {
        // Arrange
        Object nullObj = null;
        Converter dummyConverter = null;

        // Act
        UriConversions.toURL(nullObj, dummyConverter);

        // Exception is expected – no further assertions
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_UriWithUnsupportedScheme_ThrowsIllegalArgumentException() {
        // Arrange
        // "mailto:" scheme is not hierarchical; URI.toURL() throws IllegalArgumentException
        URI mailtoUri = URI.create("mailto:someone@example.com");
        Converter dummyConverter = null;

        // Act
        UriConversions.toURL(mailtoUri, dummyConverter);

        // Exception is expected – no further assertions
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_MalformedUri_ThrowsIllegalArgumentException() {
        // Arrange
        // This URI is syntactically valid but contains an illegal character in the host part,
        // causing URI.toURL() to throw a MalformedURLException which is wrapped.
        URI malformedUri = URI.create("http://exa mple.com");
        Converter dummyConverter = null;

        // Act
        UriConversions.toURL(malformedUri, dummyConverter);

        // Exception is expected – no further assertions
    }

    /*** ----------------------------------------------------------------------
     *  Additional sanity checks
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testToMap_DoesNotModifyOriginalUri() {
        // Arrange
        URI original = URI.create("http://original.com");
        Converter dummyConverter = null;

        // Act
        Map map = UriConversions.toMap(original, dummyConverter);
        // Mutate the map (should not affect the original URI instance)
        map.put("extra", "value");

        // Assert
        assertEquals("Original URI must stay unchanged", "http://original.com", original.toString());
        assertEquals("Map must still contain the original URI string under URI_KEY",
                original.toString(), map.get(URI_KEY));
    }

    @Test
    public void testToURL_ReturnedUrlIsIndependentFromOriginalUri() throws Exception {
        // Arrange
        URI uri = new URI("http://host.com/path");
        Converter dummyConverter = null;

        // Act
        URL url = UriConversions.toURL(uri, dummyConverter);
        // Change the URI after conversion
        URI altered = new URI("http://different.com/other");
        // (uri variable still points to the original instance; we just created a new one)

        // Assert
        assertEquals("URL should reflect the original URI, not any later URI objects",
                "http://host.com/path", url.toString());
    }
}
