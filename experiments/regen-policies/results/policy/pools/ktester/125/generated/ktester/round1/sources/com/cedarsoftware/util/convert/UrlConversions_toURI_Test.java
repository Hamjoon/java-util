package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toURI_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * A {@link URL} subclass that deliberately throws a {@link URISyntaxException}
     * when {@link #toURI()} is called. Used to verify the exception‑handling
     * path of {@link UrlConversions#toURI(Object, Converter)}.
     */
//     private static final class BadUrl extends URL {

        BadUrl() throws MalformedURLException {
            super("http", "example.com", "/bad");
        }

        @Override
        public URI toURI() throws URISyntaxException {
            throw new URISyntaxException("bad", "forced failure");
        }
    }

    /**
     * Parameter source for successful conversion cases.
     * Each element provides a URL string and the expected URI string.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of("http://example.com/path", "http://example.com/path"), Arguments.of("https://host:8080/abc/def?x=1&y=2#section", "https://host:8080/abc/def?x=1&y=2#section"));
    }

    @Test
    void toURI_convertsValidUrlToUri() throws Exception {
        // GIVEN
        URL url = new URL("http://example.com/path?query=1#fragment");
        // WHEN
        URI result = UrlConversions.toURI(url, mockConverter);
        // THEN
        assertEquals(url.toURI(), result, "The returned URI should match URL#toURI()");
    }

    @Test
    void toURI_whenUrlToUriThrows_throwsIllegalArgumentException() throws Exception {
        // GIVEN
        // URL that is syntactically valid but its toURI() will throw URISyntaxException
        URL badUrl = new URL("http://example.com/pipe|char");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(badUrl, mockConverter), "Expected IllegalArgumentException when URL#toURI() fails");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"), "Exception message should contain the expected prefix");
        assertNotNull(ex.getCause(), "Cause should be the original URISyntaxException");
        assertTrue(ex.getCause() instanceof URISyntaxException, "Cause should be an instance of URISyntaxException");
    }

    @ParameterizedTest(name = "Valid URL \"{0}\" should be converted to expected URI")
    @MethodSource("successfulConversionProvider")
    void toURI_successfulConversion(String urlString, String expectedUriString) throws Exception {
        // GIVEN
        URL url = new URL(urlString);
        URI expected = URI.create(expectedUriString);
        // WHEN
        URI actual = UrlConversions.toURI(url, mockConverter);
        // THEN
        assertEquals(expected, actual, () -> "Converted URI does not match expected for URL: " + urlString);
    }

    @Test
    void toURI_nullFrom_throwsIllegalArgumentExceptionWrappingNPE() {
        // GIVEN: a null 'from' argument
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(null, mockConverter), "Method should wrap NullPointerException in IllegalArgumentException");
        assertNotNull(ex.getCause(), "Cause must not be null");
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"), "Exception message should contain the expected prefix");
    }

    @Test
    void toURI_invalidType_throwsClassCastException() {
        // GIVEN: a String instead of a URL
        String notAUrl = "http://example.com";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UrlConversions.toURI(notAUrl, mockConverter), "Passing a non‑URL object should result in ClassCastException");
    }

    @Test
    void toURI_malformedUrlTriggersURISyntaxException_wrappedInIllegalArgumentException() throws Exception {
        // GIVEN: a URL that is syntactically valid but contains characters illegal in a URI
        // The pipe character '|' is not allowed in a URI path.
        URL url = new URL("http://example.com/pipe|char");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(url, mockConverter), "Expected IllegalArgumentException when URL#toURI() throws URISyntaxException");
        assertNotNull(ex.getCause(), "Cause should be the original URISyntaxException");
        assertTrue(ex.getCause() instanceof URISyntaxException, "Cause must be an instance of URISyntaxException");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"), "Exception message should contain the expected prefix");
    }
}