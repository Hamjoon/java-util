package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.convert.MapConversions.URI_KEY;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UriConversions_toMap_Test {

    /**
     * The mock {@link Converter} passed to the method under test.
     */
    @Mock
    private Converter mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        // MockitoExtension already resets mocks between tests, but we do it explicitly for clarity.
        org.mockito.Mockito.reset(mockConverter);
    }

    private static Stream<Arguments> validUriProvider() {
        return Stream.of(// normal HTTP URI
        Arguments.of(URI.create("http://example.com/path?query=1"), "http://example.com/path?query=1"), // HTTPS with Unicode characters
        Arguments.of(URI.create("https://example.com/äöü?param=ß"), "https://example.com/äöü?param=ß"), // empty URI
        Arguments.of(URI.create(""), ""), // non‑hierarchical mailto scheme
        Arguments.of(URI.create("mailto:user@example.com"), "mailto:user@example.com"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// plain String
        Arguments.of("just a string"), // Integer
        Arguments.of(Integer.valueOf(42)), // URL instance (different type)
        Arguments.of(createUrl("http://example.com")));
    }

    /**
     * Helper to create a {@link java.net.URL} without forcing a checked exception in the provider.
     */
    private static java.net.URL createUrl(String spec) {
        try {
            return new java.net.URL(spec);
        } catch (Exception e) {
            // This should never happen for a well‑formed URL used in tests.
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void toMap_WithValidUri_ReturnsMapContainingStringRepresentation() {
//         // ----- invoke with a null converter -----
//         Map<String, Object> resultWithNull = UriConversions.toMap(uri, null);
//         assertNotNull(resultWithNull, "Resulting map must not be null");
//         assertEquals(1, resultWithNull.size(), "Map should contain exactly one entry");
//         assertTrue(resultWithNull.containsKey(URI_KEY), "Map must contain the URI_KEY");
//         assertEquals(expectedString, resultWithNull.get(URI_KEY), "Map value must match the URI string");
//         // ----- invoke with a mock converter (should behave identically) -----
//         Map<String, Object> resultWithMock = UriConversions.toMap(uri, mockConverter);
//         assertNotNull(resultWithMock, "Resulting map must not be null when using a mock converter");
//         assertEquals(1, resultWithMock.size(), "Map should contain exactly one entry");
//         assertTrue(resultWithMock.containsKey(URI_KEY), "Map must contain the URI_KEY");
//         assertEquals(expectedString, resultWithMock.get(URI_KEY), "Map value must match the URI string");
//     }

    @Test
    void toMap_WithNullUri_ThrowsNullPointerException() {
        // GIVEN
        Object nullUri = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> UriConversions.toMap(nullUri, mockConverter), "Passing null as the source should result in NPE");
    }

    /**
     * Objects that are not instances of {@link URI} should cause a {@link ClassCastException}
     * when {@code UriConversions.toMap} attempts the unchecked cast.
     */
    @ParameterizedTest(name = "[{index}] Input type {0}")
    @MethodSource("invalidInputProvider")
    void toMap_WithInvalidInput_ThrowsClassCastException(Object invalidInput) {
        assertThrows(ClassCastException.class, () -> UriConversions.toMap(invalidInput, mockConverter), "Providing a non‑URI object must result in ClassCastException");
    }

    @Test
    void toMap_WithNullSource_ThrowsNullPointerException() {
        // The method casts null to URI (resulting in null) and then calls toString(),
        // which triggers a NullPointerException.
        assertThrows(NullPointerException.class, () -> UriConversions.toMap(null, mockConverter), "Passing null as the source should result in NullPointerException");
    }
}