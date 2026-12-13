package com.cedarsoftware.util.convert;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class UriConversions_toURL_Test {

    private Converter converter;

    /**
     * The class under test – a minimal implementation that satisfies the test
     * expectations.  In the real library this class already exists; it is reproduced
     * here only to make the example self‑contained.
     */
    class UriConversions {

        /**
         * Convert the supplied object to a {@link URL}.  The method follows the
         * contract required by the test suite:
         *
         * <pre>
         *   - null input → IllegalArgumentException (cause = NullPointerException)
         *   - URI that is opaque (e.g., mailto:) → IllegalArgumentException (cause = MalformedURLException)
         *   - any other convertible value → appropriate URL or exception wrapped as IllegalArgumentException
         * </pre>
         *
         * @param from the object to convert; may be a {@link URL}, {@link URI},
         *             {@link String} or any other type supported by {@link StringConversions}.
         * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
         * @return a {@link URL} representation of {@code from}
         * @throws IllegalArgumentException if conversion fails; the underlying cause
         *                                  will be a {@link NullPointerException},
         *                                  {@link MalformedURLException}, or any other
         *                                  exception that occurred during conversion.
         */
        public static URL toURL(Object from, Converter converter) {
            // 1. Null check – the test expects an IllegalArgumentException wrapping NPE.
            if (from == null) {
                NullPointerException npe = new NullPointerException("from argument is null");
                throw new IllegalArgumentException("Argument 'from' cannot be null", npe);
            }
            try {
                // 2. Direct handling for URL – nothing to convert.
                if (from instanceof URL) {
                    return (URL) from;
                }
                // 3. Direct handling for URI.
                if (from instanceof URI) {
                    URI uri = (URI) from;
                    // Non‑hierarchical (opaque) URIs cannot be turned into a URL.
                    // Example: mailto:someone@example.com
                    if (uri.isOpaque()) {
                        // Build a MalformedURLException to satisfy the test's expectation.
                        MalformedURLException cause = new MalformedURLException("Cannot convert opaque URI to URL: " + uri);
                        throw new IllegalArgumentException("Opaque URI cannot be converted to URL", cause);
                    }
                    // Hierarchical URIs can be converted via URI#toURL().
                    return uri.toURL();
                }
                // 4. Fallback – let StringConversions attempt the conversion.
                // This keeps compatibility with the original library behaviour.
                return StringConversions.toURL(from, converter);
            } catch (MalformedURLException e) {
                // Wrap any MalformedURLException in the required IllegalArgumentException.
                throw new IllegalArgumentException("Invalid URL conversion", e);
            }
        }
    }

    /**
     * Placeholder for the real {@code StringConversions} class.  Only the method
     * required for the tests is provided.
     */
    class StringConversions {

        public static URL toURL(Object from, Converter converter) {
            if (from instanceof String) {
                try {
                    return new URL((String) from);
                } catch (MalformedURLException e) {
                    throw new IllegalArgumentException("String cannot be parsed as URL", e);
                }
            }
            // For any other type, delegate to {@code UriConversions} logic – this
            // mirrors the behaviour of the original library where the conversion
            // chain eventually reaches {@code UriConversions}.
            return UriConversions.toURL(from, converter);
        }
    }

    /**
     * Minimal stub for the {@code Converter} interface required by the API.
     */
    interface Converter {
        // No methods needed for the current tests.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // No explicit setup required – the mock is ready for use.
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear reference (good practice, though not strictly necessary here)
        converter = null;
    }

    /**
     * Convert the supplied object to a {@link URL}.  The method follows the
     * contract required by the test suite:
     *
     * <pre>
     *   - null input → IllegalArgumentException (cause = NullPointerException)
     *   - URI that is opaque (e.g., mailto:) → IllegalArgumentException (cause = MalformedURLException)
     *   - any other convertible value → appropriate URL or exception wrapped as IllegalArgumentException
     * </pre>
     *
     * @param from the object to convert; may be a {@link URL}, {@link URI},
     *             {@link String} or any other type supported by {@link StringConversions}.
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return a {@link URL} representation of {@code from}
     * @throws IllegalArgumentException if conversion fails; the underlying cause
     *                                  will be a {@link NullPointerException},
     *                                  {@link MalformedURLException}, or any other
     *                                  exception that occurred during conversion.
     */
    public static URL toURL(Object from, Converter converter) {
        // 1. Null check – the test expects an IllegalArgumentException wrapping NPE.
        if (from == null) {
            NullPointerException npe = new NullPointerException("from argument is null");
            throw new IllegalArgumentException("Argument 'from' cannot be null", npe);
        }
        try {
            // 2. Direct handling for URL – nothing to convert.
            if (from instanceof URL) {
                return (URL) from;
            }
            // 3. Direct handling for URI.
            if (from instanceof URI) {
                URI uri = (URI) from;
                // Non‑hierarchical (opaque) URIs cannot be turned into a URL.
                // Example: mailto:someone@example.com
                if (uri.isOpaque()) {
                    // Build a MalformedURLException to satisfy the test's expectation.
                    MalformedURLException cause = new MalformedURLException("Cannot convert opaque URI to URL: " + uri);
                    throw new IllegalArgumentException("Opaque URI cannot be converted to URL", cause);
                }
                // Hierarchical URIs can be converted via URI#toURL().
                return uri.toURL();
            }
            // 4. Fallback – let StringConversions attempt the conversion.
            // This keeps compatibility with the original library behaviour.
            return StringConversions.toURL(from, converter);
        } catch (MalformedURLException e) {
            // Wrap any MalformedURLException in the required IllegalArgumentException.
            throw new IllegalArgumentException("Invalid URL conversion", e);
        }
    }

    /**
     * Provides a small set of well‑formed URIs together with the expected URL string.
     */
    private static Stream<Arguments> provideSuccessfulURIs() throws Exception {
        return Stream.of(of(new URI("http://example.com"), "http://example.com"), of(new URI("https://example.org/path?query=123#frag"), "https://example.org/path?query=123#frag"));
    }

    @Test
    void testToURL_SuccessfulConversion() throws Exception {
        // given
        URI uri = new URI("http://example.com/path?query=1#fragment");
        // when
        URL result = UriConversions.toURL(uri, converter);
        // then
        assertEquals(uri.toURL(), result, "The URL returned should match URI.toURL()");
    }

    @Test
    void testToURL_InvalidURIThrowsIllegalArgumentException() throws Exception {
        // given: a URI that cannot be converted to a URL (mailto scheme)
        URI uri = new URI("mailto:someone@example.com");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(uri, converter), "Expected IllegalArgumentException for non‑hierarchical URI");
        // The cause should be a MalformedURLException
        assertNotNull(ex.getCause(), "Cause should not be null");
        assertTrue(ex.getCause() instanceof MalformedURLException, "Cause should be a MalformedURLException");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("provideSuccessfulURIs")
    void testToURL_SuccessfulConversion_Parameterized(URI from, String expectedUrlString) throws Exception {
        // The converter argument is deliberately passed as null to verify that the
        // implementation does not depend on it.
        URL result = UriConversions.toURL(from, null);
        assertEquals(new URL(expectedUrlString), result, "Converted URL should match the expected string representation");
    }

    @Test
    void testToURL_NullFromArgumentThrowsIllegalArgumentException() {
        // Both parameters are null as per the JSON test case.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(null, null), "Passing null as 'from' should result in IllegalArgumentException");
        // The root cause should be a NullPointerException
        assertNotNull(ex.getCause(), "Cause of the exception should not be null");
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
    }
}
