package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UriConversions_toMap_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    private static Stream<Arguments> validUriProvider() {
        // normal URI, mockConverter (default mock)
        URI uri1 = URI.create("http://example.com/path?query=1");
        // file URI, a dummy (non‑null) converter – we can reuse the mock
        URI uri2 = URI.create("file:///tmp/file.txt");
        return Stream.of(Arguments.of(uri1, null, "http://example.com/path?query=1"), Arguments.of(uri2, null, "file:///tmp/file.txt"));
    }

    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(// String
        Arguments.of("http://example.com"), // Integer
        Arguments.of(12345));
    }

    @Test
    void toMap_returnsMapContainingUriString() {
        // given
        URI uri = URI.create("https://example.com/path?query=1");
        // when
        Map<String, Object> result = UriConversions.toMap(uri, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URI_KEY), "Map should contain the URI_KEY");
        assertEquals(uri.toString(), result.get(URI_KEY), "Value for URI_KEY should be the URI string");
    }

    @Test
    void toMap_throwsClassCastException_whenFromIsNotUri() {
        // given
        Object notAUri = "not a uri";
        // when / then
        assertThrows(ClassCastException.class, () -> UriConversions.toMap(notAUri, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Null from argument – should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void toMap_throwsNullPointerException_whenFromIsNull() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> UriConversions.toMap(nullFrom, mockConverter), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid type for from – ClassCastException cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("invalidFromProvider")
    void toMap_throwsClassCastException_whenFromIsInvalid(Object invalidFrom) {
        assertThrows(ClassCastException.class, () -> UriConversions.toMap(invalidFrom, mockConverter), "Non‑URI input should cause ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Empty URI string – map should contain empty string value
     * -------------------------------------------------------------- */
    @Test
    void toMap_handlesEmptyUriString() throws Exception {
        // given
        URI emptyUri = new URI("");
        // when
        Map<String, Object> result = UriConversions.toMap(emptyUri, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("", result.get(URI_KEY), "Empty URI should be represented by an empty string");
    }

    /* --------------------------------------------------------------
     *  Complex URI with fragment and encoded characters
     * -------------------------------------------------------------- */
    @Test
    void toMap_preservesComplexUriString() throws Exception {
        // given
        URI complexUri = new URI("https://user:pass@example.com:8080/path%20with%20spaces?query=val%26ue#frag%20ment");
        // when
        Map<String, Object> result = UriConversions.toMap(complexUri, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(complexUri.toString(), result.get(URI_KEY), "Complex URI string must be preserved exactly");
    }

    /* --------------------------------------------------------------
     *  Distinct map instances per call – ensure no caching
     * -------------------------------------------------------------- */
    @Test
    void toMap_returnsDistinctMapInstancesOnRepeatedCalls() {
        // given
        URI uri = URI.create("http://example.com");
        // when
        Map<String, Object> first = UriConversions.toMap(uri, mockConverter);
        Map<String, Object> second = UriConversions.toMap(uri, mockConverter);
        // then
        assertNotSame(first, second, "Each call should produce a new map instance");
        // also verify both contain the correct data
        assertEquals(uri.toString(), first.get(URI_KEY));
        assertEquals(uri.toString(), second.get(URI_KEY));
    }

    /* --------------------------------------------------------------
     *  Converter argument unused – pass a converter that would throw if used
     * -------------------------------------------------------------- */
    @Test
    void toMap_ignoresConverterArgument_evenIfItThrowsOnUse() {
        // given: a mock Converter that throws on any interaction
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        URI uri = URI.create("http://example.com");
        // when
        Map<String, Object> result = UriConversions.toMap(uri, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(uri.toString(), result.get(URI_KEY), "Method must succeed and ignore the converter argument");
    }
}
