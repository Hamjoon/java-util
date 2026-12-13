package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UriConversions_toURL_Test {

    @Mock
    Converter // the Converter parameter is not used by the method, but we provide a mock
    mockConverter;

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// standard HTTP URI
        Arguments.of(URI.create("http://example.com/path?query=1"), "http://example.com/path?query=1"), // file scheme
        Arguments.of(URI.create("file:/tmp/test.txt"), "file:/tmp/test.txt"), // Unicode characters and percent‑encoded space
        Arguments.of(URI.create("http://example.com/pa%20th/ünïçødé"), "http://example.com/pa%20th/ünïçødé"), // empty path (root URL)
        Arguments.of(URI.create("http://example.com"), "http://example.com"), // non‑null Converter argument (method should ignore it)
        Arguments.of(URI.create("http://example.com/unused"), "http://example.com/unused"));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(// mailto scheme – cannot be represented as a URL
        Arguments.of(URI.create("mailto:someone@example.com"), IllegalArgumentException.class, MalformedURLException.class), // relative URI – URI.toURL() throws MalformedURLException
        Arguments.of(URI.create("/relative/path"), IllegalArgumentException.class, MalformedURLException.class), // null input – wrapped NullPointerException (already covered above,
        // but kept here for completeness of the parameterized test)
        Arguments.of(null, IllegalArgumentException.class, NullPointerException.class));
    }

    @Test
    void toURL_convertsValidUriToUrl() throws Exception {
        // given
        URI uri = new URI("http://example.com/path?query=1");
        // when
        URL result = UriConversions.toURL(uri, mockConverter);
        // then
        assertEquals(uri.toURL(), result);
    }

    @Test
    void toURL_whenUriCannotBeConverted_throwsIllegalArgumentException() throws Exception {
        // given: a URI that cannot be turned into a URL (mailto scheme is non‑hierarchical)
        URI uri = new URI("mailto:someone@example.com");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(uri, mockConverter));
        // verify that the cause is a MalformedURLException and the message contains the original URI
        assertTrue(ex.getCause() instanceof MalformedURLException, "Cause should be MalformedURLException");
        assertTrue(ex.getMessage().contains(uri.toString()), "Exception message should contain the original URI");
    }

    @ParameterizedTest(name = "[{index}] toURL converts {0} to expected URL")
    @MethodSource("successfulConversionProvider")
    void toURL_successfulConversions(URI inputUri, String expectedUrlString) throws Exception {
        // when
        URL result = UriConversions.toURL(inputUri, mockConverter);
        // then
        assertEquals(new URL(expectedUrlString), result, "The resulting URL should match the expected value");
    }

    @Test
    void toURL_nullFrom_argumentWrappedInIllegalArgumentException() {
        // given a null 'from' argument
        Object nullFrom = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UriConversions.toURL(nullFrom, mockConverter));
        // The cause should be a NullPointerException because the cast yields null
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException when 'from' is null");
    }

    @Test
    void toURL_invalidType_throwsClassCastException() {
        // given a non‑URI object (String)
        Object notAUri = "not a URI";
        // when / then
        assertThrows(ClassCastException.class, () -> UriConversions.toURL(notAUri, mockConverter), "A ClassCastException is expected when 'from' is not a URI");
    }

    @ParameterizedTest(name = "[{index}] toURL throws IllegalArgumentException for {0}")
    @MethodSource("exceptionalConversionProvider")
    void toURL_exceptionalConversions(Object input, Class<? extends Throwable> expectedRootException, Class<? extends Throwable> expectedCause) {
        // when / then
        Throwable thrown = assertThrows(expectedRootException, () -> UriConversions.toURL(input, mockConverter));
        // Verify the cause type, if an expected cause is supplied
        if (expectedCause != null) {
            assertNotNull(thrown.getCause(), "The thrown exception should have a cause");
            assertTrue(expectedCause.isInstance(thrown.getCause()), () -> "Expected cause to be " + expectedCause.getSimpleName() + " but was " + thrown.getCause().getClass().getSimpleName());
        }
    }
}
