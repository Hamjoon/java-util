package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UriConversions_toMap_Test {

    @Mock
    Converter // not used by the method but required by the signature
    converter;

    private static Stream<Arguments> provideValidUriCases() throws Exception {
        return Stream.of(// normal absolute URI
        Arguments.of(new URI("http://example.com/path?query=1"), "http://example.com/path?query=1"), // empty URI string
        Arguments.of(new URI(""), ""), // file‑scheme URI
        Arguments.of(new URI("file:///tmp/file.txt"), "file:///tmp/file.txt"), // URI with fragment
        Arguments.of(new URI("http://example.com/path#section"), "http://example.com/path#section"), // URI containing Unicode characters
        Arguments.of(new URI("http://例子.测试/路径?查询=值"), "http://例子.测试/路径?查询=值"), // IPv6 host URI
        Arguments.of(new URI("http://[2001:db8::1]/index.html"), "http://[2001:db8::1]/index.html"), // Opaque URI (mailto)
        Arguments.of(new URI("mailto:user@example.com"), "mailto:user@example.com"), // Relative URI
        Arguments.of(new URI("../relative/path"), "../relative/path"));
    }

    @Test
    void toMap_withValidUri_returnsMapContainingUriString() {
        // given
        URI uri = URI.create("http://example.com/path?query=123");
        // when
        Map<String, Object> result = UriConversions.toMap(uri, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URI_KEY), "Map should contain the URI_KEY");
        assertEquals(uri.toString(), result.get(URI_KEY), "Map value should be the URI string");
    }

    @Test
    void toMap_withNonUriObject_throwsClassCastException() {
        // given
        Object notAUri = "just a string";
        // when / then
        assertThrows(ClassCastException.class, () -> UriConversions.toMap(notAUri, converter), "Supplying a non‑URI object should cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Null source object – the method attempts to cast and should
     *  therefore throw NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void toMap_withNullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> UriConversions.toMap(nullFrom, converter), "Passing a null source should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Verify that a non‑null Converter argument does not affect the
     *  result (the method ignores the converter).
     * -------------------------------------------------------------- */
    @Test
    void toMap_withNonNullConverter_ignoresConverterArgument() {
        // given
        URI uri = URI.create("https://example.org");
        // Using the @Mock instance 'converter' which is non‑null
        // (alternatively, a real instance could be created if Converter is concrete)
        // when
        Map<String, Object> result = UriConversions.toMap(uri, converter);
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(uri.toString(), result.get(URI_KEY), "Result should be identical regardless of the Converter argument");
    }
}
