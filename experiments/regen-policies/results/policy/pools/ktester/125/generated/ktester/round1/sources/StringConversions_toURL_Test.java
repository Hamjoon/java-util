package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURL_Test {

    /**
     * Shared {@link Converter} instance – not used by the method but required by the signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a {@link ConverterOptions} instance.
        // Using a default‑constructed options object provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validUrlProvider() {
        return Stream.of(// simple HTTP
        arguments("http://example.com", "http://example.com"), // HTTPS with user‑info, port, query and fragment
        arguments("https://user:pass@example.org:8080/path?query=1#frag", "https://user:pass@example.org:8080/path?query=1#frag"), // mailto scheme
        arguments("mailto:user@example.com", "mailto:user@example.com"), // file scheme (Windows style)
        arguments("file:///C:/path/to/file.txt", "file:///C:/path/to/file.txt"), // IPv6 literal with brackets and explicit port
        arguments("http://[2001:db8::1]:8080/", "http://[2001:db8::1]:8080/"), // localhost with port 0 (allowed)
        arguments("http://localhost:0/", "http://localhost:0/"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> illegalUrlProvider() {
        return Stream.of(// malformed scheme
        arguments("ht!tp://bad url"), // incomplete URL (missing host)
        arguments("http://"), // whitespace not trimmed
        arguments("  http://example.com  "), // raw Unicode characters (non‑ASCII)
        arguments("http://例子.测试"), // relative path without scheme
        arguments("/relative/path.html"), // missing scheme altogether
        arguments("www.example.com/resource"), // port number out of range
        arguments("http://example.com:99999/"), // unknown protocol scheme
        arguments("foo://example.com"), // illegal character in path
        arguments("http://example.com/invalid|path"), // IPv6 literal without brackets
        arguments("http://2001:db8::1/"), // malformed scheme format (empty scheme)
        arguments(":/example.com"), // only one slash after scheme
        arguments("http:/example.com"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> nonStringProvider() {
        return Stream.of(arguments(new StringBuilder("http://example.com")), arguments(12345), arguments(new Object()));
    }

    @Test
    void toURL_NullInput_ReturnsNull() {
        // given
        Object input = null;
        // when
        URL result = StringConversions.toURL(input, converter);
        // then
        assertNull(result, "A null input should result in a null URL");
    }

    @Test
    void toURL_EmptyString_ReturnsNull() {
        // given
        Object input = "";
        // when
        URL result = StringConversions.toURL(input, converter);
        // then
        assertNull(result, "An empty string should result in a null URL");
    }

    @Test
    void toURL_ValidUrlString_ReturnsUrl() {
        // given
        String urlString = "https://example.com/path?query=1#fragment";
        Object input = urlString;
        // when
        URL result = StringConversions.toURL(input, converter);
        // then
        assertNotNull(result, "Resulting URL should not be null for a valid string");
        assertEquals(urlString, result.toString(), "The URL string representation must match the input");
    }

    @Test
    void toURL_InvalidUrlString_ThrowsIllegalArgumentException() {
        // given
        String badUrl = "ht!tp://[invalid]";
        Object input = badUrl;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(input, converter), "Invalid URL strings must cause IllegalArgumentException");
        // optional: verify that the cause is the original exception from URI/URL creation
        assertNotNull(ex.getCause(), "The thrown exception should have a cause");
    }

    @ParameterizedTest(name = "[{index}] non‑String input: {0}")
    @MethodSource("nonStringProvider")
    void toURL_NonStringInput_ThrowsClassCastException(Object input) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toURL(input, converter), "Passing a non‑String object should cause ClassCastException");
    }
}