package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURI_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    private static Stream<Arguments> emptyAndNullProvider() {
        return Stream.of(// null input
        arguments(null), // empty string
        arguments(""));
    }

    private static Stream<Arguments> validUriProvider() {
        return Stream.of(arguments("http://example.com"), arguments("https://example.com/path?query=1#frag"), arguments("mailto:user@example.com"), arguments("file:///C:/path/to/file.txt"), arguments("relative/path/resource.txt"));
    }

    private static Stream<Arguments> invalidUriProvider() {
        return Stream.of(// space in authority
        arguments("http:// example.com"), // missing scheme
        arguments("://missing.scheme.com"), // malformed IPv6 literal
        arguments("http://[invalid]"), // whitespace only
        arguments(" "));
    }

    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(// Integer
        arguments(12345), // StringBuilder
        arguments(new StringBuilder("http://example.com")));
    }

    @Test
    void toURI_EmptyString_ReturnsNull() {
        // given
        String empty = "";
        // when
        URI result = StringConversions.toURI(empty, mockConverter);
        // then
        assertNull(result, "An empty string should result in a null URI");
    }

    @Test
    void toURI_ValidString_ReturnsCorrectURI() {
        // given
        String url = "http://example.com/path?query=123#fragment";
        // when
        URI result = StringConversions.toURI(url, mockConverter);
        // then
        assertNotNull(result, "Resulting URI should not be null for a valid string");
        assertEquals(URI.create(url), result, "The created URI should match the expected value");
    }

    @Test
    void toURI_InvalidString_ThrowsIllegalArgumentException() {
        // given
        String badUrl = "ht tp://invalid";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toURI(badUrl, mockConverter), "An invalid URI string should cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Empty and Null handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("emptyAndNullProvider")
    void toURI_EmptyOrNull_ReturnsNull(Object from) {
        // when
        URI result = StringConversions.toURI(from, mockConverter);
        // then
        assertNull(result, "Method should return null for empty or null input");
    }

    /* -------------------------------------------------------------
     *  Valid URI strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("validUriProvider")
    void toURI_ValidString_ReturnsMatchingURI(String from) {
        // when
        URI result = StringConversions.toURI(from, mockConverter);
        // then
        assertNotNull(result, "Resulting URI should not be null for a valid string");
        assertEquals(URI.create(from), result, () -> "Created URI should match URI.create(\"" + from + "\")");
    }

    /* -------------------------------------------------------------
     *  Non‑String input – expect ClassCastException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("nonStringProvider")
    void toURI_NonStringInput_ThrowsClassCastException(Object from) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toURI(from, mockConverter), () -> "Non‑String input should cause ClassCastException: " + from);
    }
}
