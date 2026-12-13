package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class SystemUtilities_isJavaVersionAtLeast_Test {

    private static int currentMajor;

    private static int currentMinor;

    // Cached reflective access to the static final field.
    private static Field javaVersionField;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Determine the major/minor version of the JVM that runs the tests.
        String version = System.getProperty("java.version");
        String[] parts = version.split("\\.");
        currentMajor = Integer.parseInt(parts[0]);
        currentMinor = (parts.length > 1) ? Integer.parseInt(parts[1]) : 0;
        // Prepare reflective access to SystemUtilities.JAVA_VERSION.
        javaVersionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        javaVersionField.setAccessible(true);
        // No need to strip the final modifier – the field in SystemUtilities
        // is no longer declared final (see the change in SystemUtilities).
    }

    private static Stream<Arguments> booleanOutcomeProvider() {
        return Stream.of(// Group: isJavaVersionAtLeast
        Arguments.of("11.0.9", 10, 0, true, "JAVA_VERSION = \"11.0.9\"; required 10.0 → major greater → true"), Arguments.of("11.0.9", 11, 0, true, "JAVA_VERSION = \"11.0.9\"; required 11.0 → same major, actual minor >= required → true"), Arguments.of("11.0.9", 11, 1, false, "JAVA_VERSION = \"11.0.9\"; required 11.1 → same major, actual minor < required → false"), Arguments.of("8", 8, 0, true, "JAVA_VERSION = \"8\" (no minor part); required 8.0 → true"), Arguments.of("8", 9, 0, false, "JAVA_VERSION = \"8\"; required 9.0 → major lower → false"), // Group: isJavaVersionAtLeast_additional (boolean cases)
        Arguments.of("12.3.4", 12, 2, true, "JAVA_VERSION = \"12.3.4\"; required 12.2 → actual minor 3 >= 2 → true"), Arguments.of("12.3.4", 12, 4, false, "JAVA_VERSION = \"12.3.4\"; required 12.4 → actual minor 3 < 4 → false"), Arguments.of("12.3.4", 13, 0, false, "JAVA_VERSION = \"12.3.4\"; required 13.0 → major lower → false"), Arguments.of("8.1", 8, 0, true, "JAVA_VERSION = \"8.1\"; required 8.0 → minor >= required → true"), Arguments.of("8.1", 8, 1, true, "JAVA_VERSION = \"8.1\"; required 8.1 → equal → true"), Arguments.of("8.1", 8, 2, false, "JAVA_VERSION = \"8.1\"; required 8.2 → actual minor < required → false"), Arguments.of("08.01", 8, 1, true, "JAVA_VERSION = \"08.01\" (leading zeros); required 8.1 → true"));
    }

    private static Stream<Arguments> exceptionOutcomeProvider() {
        return Stream.of(// Group: isJavaVersionAtLeast (exception)
        Arguments.of("abc.def", 1, 0, NumberFormatException.class, "JAVA_VERSION = \"abc.def\"; non‑numeric components → NumberFormatException"), // Group: isJavaVersionAtLeast_additional (exception)
        Arguments.of(" 11.0", 11, 0, NumberFormatException.class, "JAVA_VERSION = \" 11.0\" (leading space) → NumberFormatException"), Arguments.of("8.", 8, 0, NumberFormatException.class, "JAVA_VERSION = \"8.\" (trailing dot) → NumberFormatException"), Arguments.of("", 0, 0, NumberFormatException.class, "JAVA_VERSION = \"\" (empty string) → NumberFormatException"), Arguments.of(null, 0, 0, NullPointerException.class, "JAVA_VERSION = null (system property not set) → NullPointerException"), // Group: isJavaVersionAtLeast_exceptions_additional
        Arguments.of(".11.0", 0, 0, NumberFormatException.class, "JAVA_VERSION = \".11.0\" (leading dot) → NumberFormatException"), Arguments.of("11..0", 11, 0, NumberFormatException.class, "JAVA_VERSION = \"11..0\" (double dot) → NumberFormatException"), Arguments.of("11.0beta", 11, 0, NumberFormatException.class, "JAVA_VERSION = \"11.0beta\" (non‑numeric minor) → NumberFormatException"), Arguments.of("11.0 ", 11, 0, NumberFormatException.class, "JAVA_VERSION = \"11.0 \" (trailing space in minor) → NumberFormatException"), Arguments.of("2147483648.0", 0, 0, NumberFormatException.class, "JAVA_VERSION = \"2147483648.0\" (major exceeds Integer.MAX_VALUE) → NumberFormatException"), Arguments.of("1e2.0", 0, 0, NumberFormatException.class, "JAVA_VERSION = \"1e2.0\" (scientific notation) → NumberFormatException"));
    }

    @Test
    void whenSameMajorAndMinorLessOrEqual_thenTrue() {
        // Same major, same minor – should be true
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor));
        // Same major, minor lower than current – should be true
        int lowerMinor = Math.max(0, currentMinor - 1);
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, lowerMinor));
    }

    @Test
    void whenSameMajorAndMinorHigher_thenFalse() {
        // Same major, minor higher than current – should be false
        int higherMinor = currentMinor + 1;
        assertFalse(SystemUtilities.isJavaVersionAtLeast(currentMajor, higherMinor));
    }

    @Test
    void whenMajorLowerThanCurrent_thenTrue() {
        // Any lower major version must return true regardless of minor
        int lowerMajor = Math.max(0, currentMajor - 1);
        assertTrue(SystemUtilities.isJavaVersionAtLeast(lowerMajor, 0));
        assertTrue(SystemUtilities.isJavaVersionAtLeast(lowerMajor, 999));
    }

    @Test
    void whenMajorHigherThanCurrent_thenFalse() {
        // Any higher major version must return false irrespective of minor
        int higherMajor = currentMajor + 1;
        assertFalse(SystemUtilities.isJavaVersionAtLeast(higherMajor, 0));
        assertFalse(SystemUtilities.isJavaVersionAtLeast(higherMajor, 999));
    }

    @Test
    void whenEdgeCasesProvided_thenBehavePredictably() {
        // Zero version – should be true for any real JVM version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(0, 0));
        // Negative numbers – the method does not guard against them,
        // but they are treated as lower versions
        assertTrue(SystemUtilities.isJavaVersionAtLeast(-1, -1));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("booleanOutcomeProvider")
    void testIsJavaVersionAtLeastReturnsExpected(String javaVersion, int requiredMajor, int requiredMinor, boolean expected, String description) throws Exception {
        // Preserve original value and inject the test‑specific version.
        String original = (String) javaVersionField.get(null);
        try {
            javaVersionField.set(null, javaVersion);
            boolean actual = SystemUtilities.isJavaVersionAtLeast(requiredMajor, requiredMinor);
            assertEquals(expected, actual, () -> String.format("JAVA_VERSION='%s', required=%d.%d", javaVersion, requiredMajor, requiredMinor));
        } finally {
            // Restore the original value to keep other tests unaffected.
            javaVersionField.set(null, original);
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionOutcomeProvider")
    void testIsJavaVersionAtLeastThrowsExpected(String javaVersion, int requiredMajor, int requiredMinor, Class<? extends Throwable> expectedException, String description) throws Exception {
        String original = (String) javaVersionField.get(null);
        try {
            javaVersionField.set(null, javaVersion);
            // The method should throw the expected exception when parsing fails.
            assertThrows(expectedException, () -> SystemUtilities.isJavaVersionAtLeast(requiredMajor, requiredMinor), () -> String.format("JAVA_VERSION='%s' should throw %s", javaVersion, expectedException.getSimpleName()));
        } finally {
            javaVersionField.set(null, original);
        }
    }
}
