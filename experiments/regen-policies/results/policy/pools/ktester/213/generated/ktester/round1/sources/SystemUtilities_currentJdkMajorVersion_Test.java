package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class SystemUtilities_currentJdkMajorVersion_Test {

    private static String originalSpecVersion;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original specification version once for the whole test run
        originalSpecVersion = System.getProperty("java.specification.version");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean state – we will set the property explicitly
        // in each test, but if a test forgets, we fall back to the original value.
        if (originalSpecVersion != null) {
            System.setProperty("java.specification.version", originalSpecVersion);
        } else {
            System.clearProperty("java.specification.version");
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value after each test to avoid side‑effects on other tests.
        if (originalSpecVersion != null) {
            System.setProperty("java.specification.version", originalSpecVersion);
        } else {
            System.clearProperty("java.specification.version");
        }
    }

    /**
     * Provides a stream of valid {@code java.specification.version} values
     * together with the expected major version returned by the method.
     */
    private static Stream<Arguments> validVersionProvider() {
        return Stream.of(// legacy “1.x” format
        Arguments.of("1.8", 8), Arguments.of("1.7", 7), Arguments.of("1.10", 10), // post‑Java‑8 numeric format
        Arguments.of("9", 9), Arguments.of("11", 11), Arguments.of("17", 17), Arguments.of("20", 20), Arguments.of("24", 24));
    }

    /**
     * Provides a stream of malformed specification values together with the
     * exception class that the method is expected to throw.
     */
    private static Stream<Arguments> exceptionVersionProvider() {
        return Stream.of(// Null specification (property cleared)
        Arguments.of(null, NullPointerException.class), // Empty string – Integer.parseInt("") throws NumberFormatException
        Arguments.of("", NumberFormatException.class), // Non‑numeric after optional “1.” prefix
        Arguments.of("1.x", NumberFormatException.class), // Completely non‑numeric
        Arguments.of("abc", NumberFormatException.class), // Leading whitespace – startsWith fails, parseInt on whole string fails
        Arguments.of(" 1.8", NumberFormatException.class));
    }

    @Test
    void currentJdkMajorVersion_whenSpecStartsWith1Dot_returnsParsedMinor() {
        // "1.8" should be interpreted as JDK 8
        System.setProperty("java.specification.version", "1.8");
        int major = SystemUtilities.currentJdkMajorVersion();
        assertEquals(8, major, "Spec version '1.8' should yield major version 8");
    }

    @Test
    void currentJdkMajorVersion_whenSpecIsPlainNumber_returnsSameNumber() {
        // Versions from Java 9 onward are plain numbers
        System.setProperty("java.specification.version", "11");
        assertEquals(11, SystemUtilities.currentJdkMajorVersion());
        System.setProperty("java.specification.version", "17");
        assertEquals(17, SystemUtilities.currentJdkMajorVersion());
        System.setProperty("java.specification.version", "24");
        assertEquals(24, SystemUtilities.currentJdkMajorVersion());
    }

    @Test
    void currentJdkMajorVersion_whenSpecIsMalformed_throwsNumberFormatException() {
        // Non‑numeric after the optional "1." prefix should cause NumberFormatException
        System.setProperty("java.specification.version", "1.x");
        assertThrows(NumberFormatException.class, SystemUtilities::currentJdkMajorVersion, "Malformed spec '1.x' should throw NumberFormatException");
        System.setProperty("java.specification.version", "abc");
        assertThrows(NumberFormatException.class, SystemUtilities::currentJdkMajorVersion, "Malformed spec 'abc' should throw NumberFormatException");
    }

    @Test
    void currentJdkMajorVersion_whenSpecIsNull_throwsNullPointerException() {
        // Removing the property makes System.getProperty return null,
        // which leads to a NullPointerException when startsWith is called.
        System.clearProperty("java.specification.version");
        assertThrows(NullPointerException.class, SystemUtilities::currentJdkMajorVersion, "Null spec version should throw NullPointerException");
    }

    @ParameterizedTest(name = "Spec ''{0}'' → expected major {1}")
    @MethodSource("validVersionProvider")
    void currentJdkMajorVersion_validSpecs_returnsExpectedMajor(String spec, int expectedMajor) {
        // Arrange – set the system property to the supplied spec value
        System.setProperty("java.specification.version", spec);
        // Act – invoke the method under test
        int actual = SystemUtilities.currentJdkMajorVersion();
        // Assert – the returned major version matches the expectation
        assertEquals(expectedMajor, actual, () -> "Spec version '" + spec + "' should yield major version " + expectedMajor);
    }

    @ParameterizedTest(name = "Spec ''{0}'' → throws {1}")
    @MethodSource("exceptionVersionProvider")
    void currentJdkMajorVersion_malformedSpecs_throwsExpectedException(String spec, Class<? extends Throwable> expectedException) {
        // Arrange – set or clear the property based on the test data
        if (spec == null) {
            System.clearProperty("java.specification.version");
        } else {
            System.setProperty("java.specification.version", spec);
        }
        // Act & Assert – the method should throw the expected exception type
        assertThrows(expectedException, SystemUtilities::currentJdkMajorVersion, () -> "Spec version '" + spec + "' should throw " + expectedException.getSimpleName());
    }
}
