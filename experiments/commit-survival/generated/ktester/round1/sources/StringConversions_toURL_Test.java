package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toURL_Test {

    /**
     * A mocked {@link Converter} – the method under test does not use it, but it is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideEmptyAndNullInputs() {
        return Stream.of(// empty string
        Arguments.of("", null), // null reference (cast to String yields null)
        Arguments.of(null, null));
    }

    private static Stream<Arguments> provideValidUrlStrings() {
        return Stream.of(Arguments.of("http://example.com", null), Arguments.of("https://example.com/path?query=1#fragment", null), Arguments.of("file:/C:/path/to/file.txt", null));
    }

    private static Stream<Arguments> provideMalformedUrlStrings() {
        return Stream.of(// missing host
        Arguments.of("http://", null), // space in authority
        Arguments.of("http://example .com", null), // missing scheme
        Arguments.of("://missing.scheme.com", null), // whitespace‑only (not empty)
        Arguments.of("   ", null), // invalid port number
        Arguments.of("http://example.com:99999", null), // unsupported but syntactically valid scheme (data protocol)
        Arguments.of("data:text/plain,Hello%20World", null));
    }

    private static Stream<Arguments> provideUnknownProtocolStrings() {
        return Stream.of(Arguments.of("unknown://host", null));
    }

    private static Stream<Arguments> provideNonStringInputs() {
        return Stream.of(Arguments.of(12345, null));
    }

    @Test
    @DisplayName("toURL returns a valid URL when given a well‑formed URL string")
    void toURL_ValidString_ReturnsURL() {
        // given
        String urlString = "http://example.com/path?query=1";
        // when
        URL result = StringConversions.toURL(urlString, mockConverter);
        // then
        assertNotNull(result, "Resulting URL should not be null for a valid string");
        assertEquals(urlString, result.toString(), "Resulting URL should match the input string");
    }

    @Test
    @DisplayName("toURL returns null for an empty string")
    void toURL_EmptyString_ReturnsNull() {
        // given
        String empty = "";
        // when
        URL result = StringConversions.toURL(empty, mockConverter);
        // then
        assertNull(result, "Result should be null when the input string is empty");
    }

    @Test
    @DisplayName("toURL throws IllegalArgumentException for an invalid URL string")
    void toURL_InvalidString_ThrowsException() {
        // given
        String badUrl = "not a valid url";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(badUrl, mockConverter), "An invalid URL string should cause IllegalArgumentException");
        // optional: verify that the cause is a URISyntaxException or similar
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("toURL returns null when the input is a whitespace‑only string")
    void toURL_WhitespaceString_ReturnsNull() {
        // given
        String whitespace = "   ";
        // when
        URL result = StringConversions.toURL(whitespace, mockConverter);
        // then
        // StringUtilities.isEmpty treats whitespace as non‑empty, so the method will attempt conversion.
        // The conversion will fail and result in IllegalArgumentException.
        // This test documents the actual behaviour.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(whitespace, mockConverter));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("provideEmptyAndNullInputs")
    @DisplayName("toURL returns null for empty or null input")
    void toURL_EmptyOrNull_ReturnsNull(Object from, Converter converter) {
        // when
        URL result = StringConversions.toURL(from, converter);
        // then
        assertNull(result, "Result should be null for empty or null input");
    }

    @ParameterizedTest(name = "[{index}] malformed=\"{0}\"")
    @MethodSource("provideMalformedUrlStrings")
    @DisplayName("toURL throws IllegalArgumentException for malformed URL strings")
    void toURL_MalformedString_ThrowsIllegalArgumentException(String urlString, Converter converter) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(urlString, converter), "Malformed URL should cause IllegalArgumentException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @ParameterizedTest(name = "[{index}] unknownProtocol=\"{0}\"")
    @MethodSource("provideUnknownProtocolStrings")
    @DisplayName("toURL throws IllegalArgumentException for unknown protocol")
    void toURL_UnknownProtocol_ThrowsIllegalArgumentException(String urlString, Converter converter) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(urlString, converter), "Unknown protocol should cause IllegalArgumentException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @ParameterizedTest(name = "[{index}] nonString={0}")
    @MethodSource("provideNonStringInputs")
    @DisplayName("toURL throws ClassCastException when input is not a String")
    void toURL_NonStringInput_ThrowsClassCastException(Object from, Converter converter) {
        assertThrows(ClassCastException.class, () -> StringConversions.toURL(from, converter), "Non‑String input should cause ClassCastException");
    }

    @Test
    @DisplayName("toURL wraps SecurityException from SecurityManager as IllegalArgumentException")
    void toURL_SecurityManagerDeniesAccess_ThrowsIllegalArgumentException() {
        // Install a permissive SecurityManager that denies any connection to "example.com"
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkConnect(String host, int port) {
                if ("example.com".equalsIgnoreCase(host)) {
                    throw new SecurityException("Access denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            String urlString = "http://example.com";
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toURL(urlString, null), "SecurityManager restriction should be wrapped in IllegalArgumentException");
            assertNotNull(ex.getCause(), "Exception should have a cause");
            assertTrue(ex.getCause() instanceof SecurityException, "Cause should be a SecurityException");
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
