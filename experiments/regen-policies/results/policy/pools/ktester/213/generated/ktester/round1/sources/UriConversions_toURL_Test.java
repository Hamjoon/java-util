package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UriConversions_toURL_Test {

    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The converter is not used by UriConversions.toURL, but we provide a mock
        // to satisfy the method signature.
        mockConverter = mock(Converter.class);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of("HTTP URI", URI.create("http://example.com"), "http://example.com"), Arguments.of("File scheme", URI.create("file:///tmp/test.txt"), "file:/tmp/test.txt"), Arguments.of("FTP scheme with explicit port", URI.create("ftp://ftp.example.com:21/resource"), "ftp://ftp.example.com:21/resource"), Arguments.of("URI with fragment", URI.create("http://example.com/page#section"), "http://example.com/page#section"));
    }

    private static Stream<Arguments> failureConversionProvider() {
        return Stream.of(// Opaque URI – mailto
        Arguments.of("Opaque URI (mailto)", URI.create("mailto:user@example.com")), // Relative URI – no scheme
        Arguments.of("Relative URI", URI.create("/relative/path")), // URN scheme – opaque
        Arguments.of("URN scheme", URI.create("urn:isbn:0451450523")), // Data scheme – opaque
        Arguments.of("Data scheme", URI.create("data:text/plain;base64,SGVsbG8sIFdvcmxkIQ%3D%3D")), // Malformed URL caused by illegal character '|'
        Arguments.of("Malformed URL (illegal character '|')", URI.create("http://example.com/invalid|path")));
    }

    @Test
    void toURL_ShouldConvertValidUriToUrl() throws Exception {
        // given
        URI uri = new URI("http://example.com/path?query=1");
        // when
        URL result = UriConversions.toURL(uri, mockConverter);
        // then
        assertEquals(new URL("http://example.com/path?query=1"), result);
    }

    @Test
    void toURL_ShouldWrapMalformedURLExceptionInIllegalArgumentException() throws Exception {
        // given: a URI that is syntactically valid but cannot be turned into a URL.
        // The pipe character '|' is allowed in a URI but illegal in a URL.
        URI badUri = new URI("http://example.com/invalid|path");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(badUri, mockConverter));
        // Verify that the cause is a MalformedURLException
        assertTrue(ex.getCause() instanceof MalformedURLException, "Expected cause to be MalformedURLException");
        assertTrue(ex.getMessage().contains("Unable to convert URI to URL"), "Exception message should contain the expected text");
    }

    @Test
    void toURL_ShouldThrowClassCastException_WhenInputIsNotUri() {
        // given
        Object notAUri = "http://example.com";
        // when / then
        assertThrows(ClassCastException.class, () -> UriConversions.toURL(notAUri, mockConverter));
    }

    /* -------------------------------------------------------------
     *  Failure scenarios that must be wrapped in IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("failureConversionProvider")
    void toURL_ShouldWrapExceptionInIllegalArgumentException(String description, URI input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(input, mockConverter), () -> "Expected IllegalArgumentException for case: " + description);
        // The cause should be the original exception thrown by URI.toURL()
        assertNotNull(ex.getCause(), () -> "Cause should not be null for case: " + description);
        assertTrue(ex.getMessage().contains("Unable to convert URI to URL"), () -> "Exception message should contain the expected text for case: " + description);
    }

    @Test
    void toURL_ShouldThrowNullPointerException_WhenFromIsNull() {
        // The cast ((URI) null) triggers a NullPointerException.
        assertThrows(NullPointerException.class, () -> UriConversions.toURL(null, mockConverter));
    }
}
