package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.net.URI;
import java.net.URL;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UriConversionsTest {

    /** Helper to create a simple Converter – the implementation is not used by UriConversions. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * toMap tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toMap_ShouldReturnMapWithUriString() {
        URI uri = URI.create("http://example.com/path?query=1");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        // Verify the concrete type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify the map contains exactly one entry with the correct key and value
        assertThat(result.entrySet(), hasSize(1));
        assertThat(result, hasEntry(MapConversions.URI_KEY, uri.toString()));
    }

    @Test
    public void toMap_ShouldHandleEmptyUri() {
        URI uri = URI.create("");
        Map<String, Object> result = UriConversions.toMap(uri, dummyConverter());

        assertThat(result, hasEntry(MapConversions.URI_KEY, ""));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullInput_ShouldThrowNPE() {
        // Casting null to URI will throw NPE when uri.toString() is invoked
        UriConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WrongType_ShouldThrowClassCastException() {
        // Pass an object that is not a URI
        UriConversions.toMap("not a uri", dummyConverter());
    }

    /* ----------------------------------------------------------------------
     * toURL tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toURL_ValidHttpUri_ShouldConvertToUrl() throws Exception {
        URI uri = new URI("http://example.com");
        URL url = UriConversions.toURL(uri, dummyConverter());

        assertEquals("http://example.com", url.toString());
    }

    @Test
    public void toURL_ValidFileUri_ShouldConvertToUrl() throws Exception {
        // Using a file URI (absolute path)
        URI uri = new URI("file:///tmp/test.txt");
        URL url = UriConversions.toURL(uri, dummyConverter());

        assertEquals("file:/tmp/test.txt", url.toString());
    }

    @Test
    public void toURL_ValidComplexUri_ShouldPreserveComponents() throws Exception {
        URI uri = new URI("https", "user:pass", "example.com", 8080, "/path", "q=1", "frag");
        URL url = UriConversions.toURL(uri, dummyConverter());

        // URL's toString drops the fragment part, which is expected
        assertEquals("https://user:pass@example.com:8080/path?q=1", url.toString());
    }

    @Test
    public void toURL_NullInput_ShouldThrowNPE() {
        try {
            UriConversions.toURL(null, dummyConverter());
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected – null cannot be cast to URI
        }
    }

    @Test
    public void toURL_NonUriInput_ShouldThrowClassCastException() {
        try {
            UriConversions.toURL("not a uri", dummyConverter());
            fail("Expected ClassCastException");
        } catch (ClassCastException e) {
            // Expected
        }
    }

    @Test
    public void toURL_UnconvertibleUri_ShouldWrapExceptionInIllegalArgumentException() throws Exception {
        // mailto scheme cannot be turned into a URL, leading to MalformedURLException
        URI uri = new URI("mailto:someone@example.com");
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a MalformedURLException
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof java.net.MalformedURLException);
            assertThat(e.getMessage(), containsString("Unable to convert URI to URL"));
            assertThat(e.getMessage(), containsString(uri.toString()));
        }
    }

    @Test
    public void toURL_UriWithIllegalCharacters_ShouldWrapException() throws Exception {
        // Construct a URI that is syntactically valid but will cause toURL to fail
        // e.g., a URI with a space in the path (needs encoding)
        URI uri = new URI("http", "example.com", "/path with space", null);
        try {
            UriConversions.toURL(uri, dummyConverter());
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof java.net.MalformedURLException);
        }
    }
}
