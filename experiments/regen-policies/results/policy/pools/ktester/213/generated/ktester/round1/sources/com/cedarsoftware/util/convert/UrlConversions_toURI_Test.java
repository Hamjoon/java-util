package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.net.URI;
import java.net.URL;
import java.net.URISyntaxException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toURI_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it,
     *  but a non‑null instance is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideSuccessfulConversions() throws Exception {
        return Stream.of(Arguments.of("Standard HTTP URL", new URL("http://example.com/path?query=1"), URI.create("http://example.com/path?query=1")), Arguments.of("File URL", new URL("file:/tmp/test.txt"), URI.create("file:/tmp/test.txt")), Arguments.of("IPv6 literal host", new URL("http://[2001:db8::1]/"), URI.create("http://[2001:db8::1]/")), Arguments.of("User‑info component", new URL("http://user:pass@example.com/"), URI.create("http://user:pass@example.com/")), Arguments.of("HTTPS URL with fragment (converter argument ignored)", new URL("https://example.org/resource#section"), URI.create("https://example.org/resource#section")));
    }

    private static Stream<Arguments> provideClassCastFailures() {
        return Stream.of(Arguments.of("String instead of URL", "http://example.com"), Arguments.of("Integer instead of URL", 123));
    }

    @Test
    void toURI_convertsUrlToUriSuccessfully() throws Exception {
        // GIVEN
        URL url = new URL("http://example.com/some/path?query=123");
        // WHEN
        URI result = UrlConversions.toURI(url, mockConverter);
        // THEN
        assertEquals(new URI("http://example.com/some/path?query=123"), result, "The URI returned by UrlConversions.toURI should match the expected value");
    }

    @Test
    void toURI_wrapsExceptionInIllegalArgumentException() throws Exception {
        // GIVEN a URL mock that throws a checked exception from toURI()
        URL urlMock = mock(URL.class);
        URISyntaxException cause = new URISyntaxException("http://bad url", "Invalid URI");
        when(urlMock.toURI()).thenThrow(cause);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(urlMock, mockConverter), "UrlConversions.toURI should wrap any exception from URL.toURI in IllegalArgumentException");
        assertSame(cause, thrown.getCause(), "The cause of the IllegalArgumentException should be the original URISyntaxException");
        assertTrue(thrown.getMessage().contains("Unable to convert URL to URI"), "Exception message should contain the expected prefix");
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessfulConversions")
    void toURI_successfulConversions(String description, URL inputUrl, URI expectedUri) {
        // WHEN
        URI actual = UrlConversions.toURI(inputUrl, mockConverter);
        // THEN
        assertEquals(expectedUri, actual, () -> "Conversion failed for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Class‑cast failure cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideClassCastFailures")
    void toURI_classCastFailure(String description, Object invalidInput) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UrlConversions.toURI(invalidInput, mockConverter), () -> "Expected ClassCastException for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Null input failure case
     * ------------------------------------------------------------- */
    @Test
    void toURI_nullInputThrowsIllegalArgumentException() {
        // GIVEN a null URL reference
        URL nullUrl = null;
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(nullUrl, mockConverter), "A null URL should be wrapped in IllegalArgumentException");
        // The underlying cause is a NullPointerException from url.toURI()
        assertTrue(thrown.getCause() instanceof NullPointerException, "Cause should be NullPointerException when input URL is null");
        assertTrue(thrown.getMessage().contains("Unable to convert URL to URI"), "Exception message should contain the expected prefix");
    }
}