package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toURI_Test {

    /**
     * Mockito‑injected mock URL used by several tests.
     */
    @Mock
    private URL mockUrl;

    /**
     * Custom {@link URL} that overrides {@link URL#toURI()} to throw an unchecked
     * {@link IllegalStateException}.  Used to verify that {@code toURI} wraps
     * any throwable, not only checked exceptions.
     */
//     private static class TestUrlThrowsRuntimeException extends URL {

        TestUrlThrowsRuntimeException() throws MalformedURLException {
            super("http://example.com");
        }

        @Override
        public URI toURI() {
            throw new IllegalStateException("forced unchecked exception");
        }
    }

    /**
     * Supplies a stream of test data for {@link #toURI_successfulConversions}.
     */
    private static Stream<Arguments> successfulUrlProvider() throws MalformedURLException {
        return Stream.of(Arguments.of("Simple HTTP URL", new URL("http://example.com/path?query=1"), URI.create("http://example.com/path?query=1")), Arguments.of("File scheme URL", new URL("file:/tmp/test.txt"), URI.create("file:/tmp/test.txt")), Arguments.of("IPv6 host URL", new URL("http://[2001:db8::1]/path"), URI.create("http://[2001:db8::1]/path")), Arguments.of("User‑info URL", new URL("http://user:pass@example.com/secure"), URI.create("http://user:pass@example.com/secure")), Arguments.of("Fragment present URL", new URL("http://example.com/page#section1"), URI.create("http://example.com/page#section1")));
    }

    /**
     * Happy‑path test: a well‑formed {@link URL} should be converted to the
     * equivalent {@link URI}.
     */
    @Test
    void toURI_convertsUrlToUriSuccessfully() throws Exception {
        // given
        URL url = new URL("http://example.com/path?query=123#frag");
        // not used by the method
        Converter converter = null;
        // when
        URI result = UrlConversions.toURI(url, converter);
        // then
        assertEquals(url.toURI(), result);
    }

    /**
     * Failure test: when {@link URL#toURI()} throws an exception the method
     * must wrap it in an {@link IllegalArgumentException}.
     */
    @Test
    void toURI_wrapsExceptionInIllegalArgumentException(@Mock URL mockUrl) throws Exception {
        // given
        when(mockUrl.toURI()).thenThrow(new URISyntaxException("bad", "reason"));
        Converter converter = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(mockUrl, converter));
        // verify that the cause is the original exception and that the message contains the URL
        assertTrue(ex.getCause() instanceof URISyntaxException);
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"));
        assertTrue(ex.getMessage().contains(String.valueOf(mockUrl)));
    }

    /**
     * Happy‑path test: a variety of well‑formed {@link URL}s should be converted
     * to the equivalent {@link URI}.  The {@code converter} argument is ignored,
     * therefore {@code null} is passed.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulUrlProvider")
    void toURI_successfulConversions(String description, URL url, URI expected) {
        // given
        // not used by the method
        Converter converter = null;
        // when
        URI result = UrlConversions.toURI(url, converter);
        // then
        assertEquals(expected, result, "Converted URI does not match expected value");
    }

    /* --------------------------------------------------------------
     *  Converter argument ignored – non‑null instance
     * -------------------------------------------------------------- */
    @Test
    void toURI_converterArgumentIgnored() throws Exception {
        // given
        URL url = new URL("http://example.com/path");
        Converter converter = mock(Converter.class);
        // when
        URI result = UrlConversions.toURI(url, converter);
        // then
        assertEquals(url.toURI(), result);
    }

    /* --------------------------------------------------------------
     *  Exception handling – URISyntaxException from URL.toURI()
     * -------------------------------------------------------------- */
    @Test
    void toURI_wrapsURISyntaxException() throws Exception {
        // given: a URL that is syntactically valid but its toURI() will fail
        URL url = new URL("http://example.com/invalid^char");
        Converter converter = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(url, converter));
        assertTrue(ex.getCause() instanceof URISyntaxException, "Cause should be URISyntaxException");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"));
        assertTrue(ex.getMessage().contains(String.valueOf(url)));
    }

    /* --------------------------------------------------------------
     *  Exception handling – null URL input
     * -------------------------------------------------------------- */
    @Test
    void toURI_nullUrlInputWrappedInIllegalArgumentException() {
        // given
        Object nullUrl = null;
        Converter converter = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(nullUrl, converter));
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"));
    }

    /* --------------------------------------------------------------
     *  Exception handling – non‑URL type (ClassCastException)
     * -------------------------------------------------------------- */
    @Test
    void toURI_nonUrlInputThrowsClassCastException() {
        // given
        String notAUrl = "just a string";
        Converter converter = null;
        // when / then
        assertThrows(ClassCastException.class, () -> UrlConversions.toURI(notAUrl, converter));
    }

    /* --------------------------------------------------------------
     *  Exception handling – unchecked exception from URL.toURI()
     * -------------------------------------------------------------- */
    @Test
    void toURI_wrapsUncheckedExceptionFromUrlToURI() throws Exception {
        // given
        when(mockUrl.toURI()).thenThrow(new IllegalStateException("forced unchecked exception"));
        Converter converter = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UrlConversions.toURI(mockUrl, converter));
        assertTrue(ex.getCause() instanceof IllegalStateException, "Cause should be IllegalStateException");
        assertTrue(ex.getMessage().contains("Unable to convert URL to URI"));
    }
}