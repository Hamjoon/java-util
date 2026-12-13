package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URL;
import java.util.Map;

/**
 * JUnit 4 test suite for {@link UrlConversions}.
 *
 * The class under test is package‑private, therefore the test class resides in the same package
 * to gain access to the static methods {@code toMap} and {@code toURI}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal (happy‑path) conversion for both methods.</li>
 *   <li>Edge cases such as {@code null} input, wrong input type, and malformed URLs that provoke
 *       {@code IllegalArgumentException} from {@code toURI}.</li>
 *   <li>Verification that the map produced by {@code toMap} contains the expected key/value.</li>
 * </ul>
 */
public class UrlConversionsTest {

    /** Helper to create a minimal {@link Converter} instance required by the methods under test. */
    private static Converter createConverter() {
        // The real Converter requires a ConverterOptions instance; a default constructor is sufficient for tests.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  Extraction of public (package‑private static) method signatures
     * ------------------------------------------------------------- */
    // static Map<String, Object> toMap(Object from, Converter converter)
    // static URI toURI(Object from, Converter converter)

    /* -------------------------------------------------------------
     *  Basic happy‑path tests
     * ------------------------------------------------------------- */

    @Test
    public void toMap_ShouldReturnMapContainingUrlString() throws Exception {
        // Arrange
        URL url = new URL("https://www.example.com/path?query=1");
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the URL_KEY", result.containsKey(MapConversions.URL_KEY));
        assertEquals("Stored value must be the URL's string representation",
                     url.toString(),
                     result.get(MapConversions.URL_KEY));
    }

    @Test
    public void toURI_ShouldConvertUrlToUri() throws Exception {
        // Arrange
        URL url = new URL("http://www.example.org/resource#section");
        Converter converter = createConverter();

        // Act
        URI uri = UrlConversions.toURI(url, converter);

        // Assert
        assertNotNull("Converted URI must not be null", uri);
        assertEquals("URI string must match the URL string", url.toString(), uri.toString());
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void toMap_NullInput_ShouldThrowNullPointerException() {
        // Arrange
        Converter converter = createConverter();

        // Act
        UrlConversions.toMap(null, converter);

        // Assert – exception expected
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WrongTypeInput_ShouldThrowClassCastException() {
        // Arrange
        String notAUrl = "I am not a URL";
        Converter converter = createConverter();

        // Act
        UrlConversions.toMap(notAUrl, converter);

        // Assert – exception expected
    }

    @Test(expected = NullPointerException.class)
    public void toURI_NullInput_ShouldThrowNullPointerException() {
        // Arrange
        Converter converter = createConverter();

        // Act
        UrlConversions.toURI(null, converter);

        // Assert – exception expected
    }

    @Test(expected = ClassCastException.class)
    public void toURI_WrongTypeInput_ShouldThrowClassCastException() {
        // Arrange
        Integer notAUrl = 42;
        Converter converter = createConverter();

        // Act
        UrlConversions.toURI(notAUrl, converter);

        // Assert – exception expected
    }

    /**
     * URL.toURI throws {@link java.net.URISyntaxException} when the URL contains characters that are
     * illegal in a URI. By using a URL with a pipe character (|) we trigger that situation.
     * The {@code toURI} method should wrap the checked exception in an {@link IllegalArgumentException}.
     */
    @Test
    public void toURI_MalformedUrl_ShouldWrapExceptionInIllegalArgumentException() throws Exception {
        // Arrange
        // The URL constructor accepts the pipe character, but toURI will reject it.
        URL malformedUrl = new URL("http", "example.com", "/path|with|pipe");
        Converter converter = createConverter();

        // Act & Assert
        try {
            UrlConversions.toURI(malformedUrl, converter);
            fail("Expected IllegalArgumentException to be thrown due to URISyntaxException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to convert URL to URI"));
            assertThat(e.getCause(), instanceOf(java.net.URISyntaxException.class));
        }
    }

    /**
     * Verify that the map returned by {@code toMap} preserves insertion order when more entries are added.
     * Although {@code UrlConversions} only puts a single entry, this test demonstrates that the underlying
     * {@link CompactMap} builder is configured for insertion order.
     */
    @Test
    public void toMap_InsertionOrderPreserved() throws Exception {
        // Arrange
        URL url = new URL("https://ordered.example.com");
        Converter converter = createConverter();

        // Act
        Map<String, Object> map = UrlConversions.toMap(url, converter);
        // Add a second entry after the conversion to observe order
        map.put("secondKey", "secondValue");

        // Assert
        assertThat(map.keySet(), contains(MapConversions.URL_KEY, "secondKey"));
    }
}
