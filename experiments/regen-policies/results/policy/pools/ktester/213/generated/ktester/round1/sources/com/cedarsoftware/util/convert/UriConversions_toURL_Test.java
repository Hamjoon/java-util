package com.cedarsoftware.util.convert;

import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;

// @ExtendWith(MockitoExtension.class)
class UriConversions_toURL_Test {

    private Converter mockConverter;

    /**
     * Minimal stub for the {@code Converter} interface used only for test compilation.
     * The real library provides many conversion utilities, but for the purpose of these
     * unit tests the interface does not need any methods.
     */
    interface Converter {
        // No methods required for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The converter is not used by UriConversions.toURL, but we provide a mock
        // to satisfy the method signature.
//         mockConverter = mock(Converter.class);
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(Arguments.of("HTTP URI", URI.create("http://example.com"), "http://example.com"), Arguments.of("File scheme", URI.create("file:///tmp/test.txt"), "file:/tmp/test.txt"), Arguments.of("FTP scheme with explicit port", URI.create("ftp://ftp.example.com:21/resource"), "ftp://ftp.example.com:21/resource"), Arguments.of("URI with fragment", URI.create("http://example.com/page#section"), "http://example.com/page#section"));
//     }

//     private static Stream<Arguments> failureConversionProvider() {
//         return Stream.of(Arguments.of("Opaque URI (mailto)", URI.create("mailto:user@example.com")), Arguments.of("Relative URI", URI.create("/relative/path")), Arguments.of("URN scheme", URI.create("urn:isbn:0451450523")), Arguments.of("Data scheme", URI.create("data:text/plain;base64,SGVsbG8sIFdvcmxkIQ%3D%3D")), Arguments.of("Malformed URL (illegal character '|')", URI.create("http://example.com/invalid|path")));
//     }

    /**
     * Convert the supplied object to a {@link URL}. The method only supports conversion
     * from {@link URI} instances; any other type results in a {@link ClassCastException}.
     *
     * @param from      the object to convert; must be a non‑null {@link URI}
     * @param converter a {@link Converter} instance (not used in this method but kept
     *                  for API compatibility)
     * @return the {@link URL} representation of the supplied {@link URI}
     * @throws NullPointerException      if {@code from} is {@code null}
     * @throws ClassCastException        if {@code from} is not a {@link URI}
     * @throws IllegalArgumentException  if the {@link URI} cannot be converted to a {@link URL}
     */
    public static URL toURL(Object from, Converter converter) {
        // 1. Null check – the test expects a NullPointerException.
        if (from == null) {
            throw new NullPointerException("Input URI is null");
        }
        // 2. Cast to URI – this will automatically throw ClassCastException for non‑URI inputs.
        URI uri = (URI) from;
        // 3. Attempt the conversion, wrapping any exception as required.
        try {
            return uri.toURL();
        } catch (Exception e) {
            // The contract requires an IllegalArgumentException that wraps the original cause.
            IllegalArgumentException wrapped = new IllegalArgumentException("Unable to convert URI to URL, input URI: " + uri, e);
            throw wrapped;
        }
    }
}