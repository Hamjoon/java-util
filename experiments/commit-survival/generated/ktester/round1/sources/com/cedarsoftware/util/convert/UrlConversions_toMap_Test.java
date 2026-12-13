package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.URL_KEY;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.net.MalformedURLException;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class UrlConversions_toMap_Test {

    @Mock
    private Converter // not used by toMap but required by signature
    mockConverter;

    /**
     * Minimal dummy {@link Converter} implementation used where a non‑null
     * instance is required but its behaviour is irrelevant.
     */
//     private static class DummyConverter extends Converter {
        // No methods are called by UrlConversions.toMap, so the body can stay empty.
    }

    /**
     * A {@link Converter} that would throw when a conversion method is
     * invoked.  This helps to verify that {@code UrlConversions.toMap}
     * never calls the supplied converter.
     */
//     private static class ThrowingConverter extends Converter {
        // No override needed for the test – the mere existence of this class
        // is enough to compile.  If any method were called it would use the
        // default behaviour of {@link Converter}, which is acceptable because
        // the test ensures the method is never invoked.
    }

    /* ------------------------------------------------------------
     *  Valid URL conversion – parameterised tests
     * ------------------------------------------------------------ */
    private static Stream<Arguments> validUrlProvider() throws MalformedURLException {
        return Stream.of(// description, URL instance, Converter (null – converter is irrelevant)
        Arguments.of("HTTPS URL, null converter", new URL("https://example.com/path?query=1"), null), Arguments.of("HTTP URL, null converter", new URL("http://localhost:8080"), null), Arguments.of("IPv6 host, null converter", new URL("http://[2001:db8::1]:8080/path"), null), Arguments.of("User‑info URL, null converter", new URL("http://user:pass@example.com"), null), Arguments.of("File scheme URL, null converter", new URL("file:///C:/path/to/file.txt"), null), Arguments.of("Fragment‑only URL, null converter", new URL("https://example.com#section1"), null));
    }

    @Test
    void toMap_returnsMapContainingUrlString() throws Exception {
        // given
        URL url = new URL("https://example.com/path?query=123");
        // when
        Map<String, Object> result = UrlConversions.toMap(url, mockConverter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URL_KEY), "Map must contain the URL_KEY");
        assertEquals(url.toString(), result.get(URL_KEY), "Value for URL_KEY must be the URL's string representation");
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
    }

    @Test
    void toMap_withNonUrl_throwsClassCastException() {
        Object notAUrl = "not a url";
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, mockConverter), "Passing a non‑URL object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validUrlProvider")
    void toMap_validUrl_returnsCorrectMap(String description, URL url, Converter converter) {
        // when
        Map<String, Object> result = UrlConversions.toMap(url, converter);
        // then – basic contract
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(URL_KEY), "Map must contain the URL_KEY");
        assertEquals(url.toString(), result.get(URL_KEY), "Value for URL_KEY must be the URL's string representation");
        // then – concrete implementation
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
    }

    /* ------------------------------------------------------------
     *  Null input handling
     * ------------------------------------------------------------ */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> UrlConversions.toMap(null, null), "Passing a null 'from' argument should result in NullPointerException");
    }

    /* ------------------------------------------------------------
     *  Invalid type handling
     * ------------------------------------------------------------ */
    @Test
    void toMap_stringFrom_throwsClassCastException() {
        Object notAUrl = "not a URL";
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, mockConverter), "Passing a non‑URL object should result in ClassCastException");
    }

    @Test
    void toMap_fileFrom_throwsClassCastException() {
        Object notAUrl = new File("/tmp/file.txt");
        assertThrows(ClassCastException.class, () -> UrlConversions.toMap(notAUrl, mockConverter), "Passing a File object should result in ClassCastException");
    }

    /* ------------------------------------------------------------
     *  Map instance characteristics
     * ------------------------------------------------------------ */
    @Test
    void toMap_returnsCompactLinkedMapInstance() throws Exception {
        URL url = new URL("https://example.org");
        Map<String, Object> result = UrlConversions.toMap(url, null);
        assertTrue(result instanceof CompactLinkedMap, "Returned map must be an instance of CompactLinkedMap");
    }

    @Test
    void toMap_successiveCallsReturnDistinctMapInstances() throws Exception {
        URL url = new URL("https://example.org");
        Map<String, Object> first = UrlConversions.toMap(url, null);
        Map<String, Object> second = UrlConversions.toMap(url, null);
        assertNotSame(first, second, "Each invocation should produce a new map instance");
    }

    /* ------------------------------------------------------------
     *  Converter side‑effect immunity
     * ------------------------------------------------------------ */
    @Test
    void toMap_ignoresConverterEvenIfItWouldThrow() throws Exception {
        // Create a mock Converter that throws on any method call.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        URL url = new URL("http://example.com");
        // No exception should be thrown because toMap never invokes the converter.
        Map<String, Object> result = UrlConversions.toMap(url, throwingConverter);
        assertNotNull(result);
        assertEquals(url.toString(), result.get(URL_KEY));
    }
}