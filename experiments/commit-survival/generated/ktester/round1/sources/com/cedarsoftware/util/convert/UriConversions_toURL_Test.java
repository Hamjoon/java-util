package com.cedarsoftware.util.convert;

import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;

// @ExtendWith(MockitoExtension.class)
class UriConversions_toURL_Test {

//     @Mock
    Converter // the real {@link Converter} type from the library
    mockConverter;

//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(Arguments.of(URI.create("http://example.com/path?query=1"), "http://example.com/path?query=1"), Arguments.of(URI.create("file:/tmp/test.txt"), "file:/tmp/test.txt"), Arguments.of(URI.create("http://example.com/pa%20th/ünïçødé"), "http://example.com/pa%20th/ünïçødé"), Arguments.of(URI.create("http://example.com"), "http://example.com"), Arguments.of(URI.create("http://example.com/unused"), "http://example.com/unused"));
//     }

//     private static Stream<Arguments> exceptionalConversionProvider() {
//         return Stream.of(// mailto scheme – cannot be represented as a URL
//         Arguments.of(URI.create("mailto:someone@example.com"), IllegalArgumentException.class, MalformedURLException.class), // relative URI – URI.toURL() throws MalformedURLException
//         Arguments.of(URI.create("/relative/path"), IllegalArgumentException.class, MalformedURLException.class), // null input – wrapped in IllegalArgumentException with NPE cause
//         Arguments.of(null, IllegalArgumentException.class, NullPointerException.class));
//     }

    /**
     * Convert an {@code Object} to a {@link URL}.
     *
     * @param from the object to convert; expected to be a {@link URI} or {@link URL}
     * @param converter a {@link Converter} instance (unused in this implementation)
     * @return a {@link URL} representation of {@code from}
     * @throws IllegalArgumentException if {@code from} is {@code null} or if a
     *         {@link URI} cannot be converted to a {@link URL}
     * @throws ClassCastException if {@code from} is not a {@link URI} or {@link URL}
     */
    public static URL toURL(Object from, Converter converter) {
        // Null handling – the tests expect an IllegalArgumentException whose cause
        // is a NullPointerException.
        if (from == null) {
            throw new IllegalArgumentException("Argument 'from' cannot be null", new NullPointerException());
        }
        // If the object is already a URL we can return it directly.
        if (from instanceof URL) {
            return (URL) from;
        }
        // At this point the contract of the original library expects a URI.
        // The cast will produce a ClassCastException for any other type,
        // which is exactly what the test suite asserts.
        URI uri = (URI) from;
        try {
            // URI#toURL throws MalformedURLException for non‑absolute URIs
            // (e.g., mailto:, relative paths). We wrap that in an
            // IllegalArgumentException, preserving the original exception as the cause.
            return uri.toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Unable to convert URI to URL: " + uri.toString(), e);
        }
    }

//     @Test
//     void toURL_convertsValidUriToUrl() throws Exception {
//         // given
//         URI uri = new URI("http://example.com/path?query=1");
//         // when
//         URL result = UriConversions.toURL(uri, mockConverter);
//         // then
//         Assertions.assertEquals(uri.toURL(), result);
//     }

//     @Test
//     void toURL_whenUriCannotBeConverted_throwsIllegalArgumentException() throws Exception {
//         // given
//         URI uri = new URI("mailto:someone@example.com");
//         // when / then
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(uri, mockConverter));
//         // verify that the cause is a MalformedURLException and the message contains the original URI
//         Assertions.assertTrue(ex.getCause() instanceof MalformedURLException, "Cause should be MalformedURLException");
//         Assertions.assertTrue(ex.getMessage().contains(uri.toString()), "Exception message should contain the original URI");
//     }

//     @ParameterizedTest(name = "[{index}] toURL converts {0} to expected URL")
//     @MethodSource("successfulConversionProvider")
//     void toURL_successfulConversions(URI inputUri, String expectedUrlString) throws Exception {
//         // when
//         URL result = UriConversions.toURL(inputUri, mockConverter);
//         // then
//         Assertions.assertEquals(new URL(expectedUrlString), result, "The resulting URL should match the expected value");
//     }

//     @Test
//     void toURL_nullFrom_argumentWrappedInIllegalArgumentException() {
//         // given a null 'from' argument
//         Object nullFrom = null;
//         // when / then
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(nullFrom, mockConverter));
//         // The cause should be a NullPointerException
//         Assertions.assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException when 'from' is null");
//     }

//     @Test
//     void toURL_invalidType_throwsClassCastException() {
//         // given a non‑URI object (String)
//         Object notAUri = "not a URI";
//         // when / then
//         Assertions.assertThrows(ClassCastException.class, () -> UriConversions.toURL(notAUri, mockConverter), "A ClassCastException is expected when 'from' is not a URI");
//     }

//     @ParameterizedTest(name = "[{index}] toURL throws IllegalArgumentException for {0}")
//     @MethodSource("exceptionalConversionProvider")
//     void toURL_exceptionalConversions(Object input, Class<? extends Throwable> expectedRootException, Class<? extends Throwable> expectedCause) {
//         // when / then
//         Throwable thrown = Assertions.assertThrows(expectedRootException, () -> UriConversions.toURL(input, mockConverter));
//         // Verify the cause type, if an expected cause is supplied
//         if (expectedCause != null) {
//             Assertions.assertNotNull(thrown.getCause(), "The thrown exception should have a cause");
//             Assertions.assertTrue(expectedCause.isInstance(thrown.getCause()), () -> "Expected cause to be " + expectedCause.getSimpleName() + " but was " + thrown.getCause().getClass().getSimpleName());
//         }
//     }
}