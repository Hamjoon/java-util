package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURL_Test {

    /**
     * A shared {@link Converter} instance – the method under test does not use it, but it must be supplied.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared reference.
        converter = null;
    }

    private static Stream<Arguments> validUrlProvider() {
        return Stream.of(Arguments.of("Standard HTTP URL should be converted to a URL instance", "http://example.com", "http://example.com"), Arguments.of("HTTPS URL with path and query should be converted correctly", "https://example.com/path?query=1", "https://example.com/path?query=1"), Arguments.of("File scheme URL should be handled", // note: URL normalises the file scheme
        "file:///tmp/test.txt", "file:/tmp/test.txt"));
    }

    private static Stream<Arguments> emptyOrNullProvider() {
        return Stream.of(Arguments.of("Empty string should result in null", ""), Arguments.of("Null input should be treated as empty and return null", null));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("String with illegal characters should cause IllegalArgumentException", "http:// example .com"), Arguments.of("URI with unsupported scheme for URL conversion should throw IllegalArgumentException", "urn:isbn:0451450523"), Arguments.of("A relative URI without a scheme should cause IllegalArgumentException", "/relative/path"), Arguments.of("URL string with an out‑of‑range port number causes IllegalArgumentException", "http://example.com:99999"));
    }

    @Test
    void toURL_NullInput_ReturnsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        URL result = StringConversions.toURL(from, converter);
        // THEN
        assertNull(result, "Converting a null String should return null");
    }

    @Test
    void toURL_EmptyString_ReturnsNull() {
        // GIVEN
        Object from = "";
        // WHEN
        URL result = StringConversions.toURL(from, converter);
        // THEN
        assertNull(result, "Converting an empty String should return null");
    }

    @Test
    void toURL_ValidUrlString_ReturnsUrl() throws Exception {
        // GIVEN
        String urlString = "http://example.com/path?query=123#fragment";
        Object from = urlString;
        // WHEN
        URL result = StringConversions.toURL(from, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a well‑formed URL string");
        assertEquals(new URL(urlString), result, "The returned URL should match the input string");
    }

    @Test
    void toURL_InvalidUrlString_ThrowsIllegalArgumentException() {
        // GIVEN
        // A string that cannot be parsed as a URI/URL (space in the scheme, etc.)
        String badUrl = "ht tp://bad url";
        Object from = badUrl;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(from, converter), "An invalid URL string should cause IllegalArgumentException");
        // Verify that the cause is the original exception from URI.create / URL conversion.
        assertNotNull(ex.getCause(), "The IllegalArgumentException should have a cause");
        assertTrue(ex.getMessage().contains(badUrl), "Exception message should contain the original string");
    }

    /**
     * Valid URL strings that should be converted to a {@link URL} instance.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validUrlProvider")
    void toURL_ValidUrls(String description, String input, String expectedToString) throws Exception {
        // GIVEN
        Object from = input;
        // WHEN
        URL result = StringConversions.toURL(from, converter);
        // THEN
        assertNotNull(result, description);
        assertEquals(expectedToString, result.toString(), description);
    }

    /**
     * Empty or null inputs should result in {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyOrNullProvider")
    void toURL_EmptyOrNull_ReturnsNull(String description, Object input) {
        // WHEN
        URL result = StringConversions.toURL(input, converter);
        // THEN
        assertNull(result, description);
    }

    /**
     * Inputs that should cause an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("illegalArgumentProvider")
    void toURL_InvalidInputs_ThrowsIllegalArgumentException(String description, String input) {
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(input, converter), description);
        assertNotNull(ex.getCause(), "Cause should be present for " + description);
        assertTrue(ex.getMessage().contains(input), "Exception message must contain the offending string");
    }

    /**
     * Passing a non‑String object should result in a {@link ClassCastException}.
     */
    @Test
    void toURL_NonStringInput_ThrowsClassCastException() {
        // GIVEN
        Object from = Integer.valueOf(123);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toURL(from, converter), "Passing a non‑String object should cause ClassCastException");
    }
}
