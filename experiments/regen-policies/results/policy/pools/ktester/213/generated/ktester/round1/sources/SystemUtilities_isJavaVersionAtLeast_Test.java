package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;

// No mocks are required for this test, but kept for consistency
@ExtendWith(MockitoExtension.class)
class SystemUtilities_isJavaVersionAtLeast_Test {

    /**
     * Holds the Java version string of the JVM running the tests.
     */
    private static String javaVersion;

    /**
     * Parsed major version component of the current JVM.
     */
    private static int currentMajor;

    /**
     * Parsed minor version component of the current JVM (0 if not present).
     */
    private static int currentMinor;

    /**
     * Holds the Java version string of the JVM running the tests (original value).
     */
    private static String originalJavaVersion;

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the version information once – the SystemUtilities class reads it at class‑load time,
        // so we must use the same values the class uses.
        originalJavaVersion = System.getProperty("java.version");
        String[] parts = originalJavaVersion.split("\\.");
        currentMajor = Integer.parseInt(parts[0]);
        currentMinor = (parts.length > 1) ? Integer.parseInt(parts[1]) : 0;
    }

    @AfterEach
    void restoreJavaVersion() throws Exception {
        // Restore the original version after each test to avoid cross‑test contamination.
        setJavaVersion(originalJavaVersion);
    }

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// major < current, expect true
        Arguments.of(8, 0, "11.0", true), // same major, higher minor in version string, expect true
        Arguments.of(11, 1, "11.2", true), // exact match
        Arguments.of(11, 0, "11.0", true), // same major, requested minor higher than version's minor -> false
        Arguments.of(11, 1, "11.0", false), // required major higher than version's major -> false
        Arguments.of(11, 0, "8.0", false), // version without minor part, request same major/minor 0 -> true
        Arguments.of(9, 0, "9", true), // same major but request minor > 0 -> false
        Arguments.of(9, 1, "9", false), // version with three components, only first two are used
        Arguments.of(15, 0, "15.0.1", true), Arguments.of(15, 1, "15.0.1", false), // leading zeros are parsed as decimal numbers
        Arguments.of(8, 1, "08.01", true), Arguments.of(8, 2, "08.01", false), // negative version numbers
        Arguments.of(-10, 0, "-11.-1", false), // maximum int major
        Arguments.of(2147483647, 0, "2147483647.0", true), // required major very negative, version non‑negative
        Arguments.of(-2147483648, 0, "0.0", true), // required minor max int, version minor 0
        Arguments.of(0, 2147483647, "0.0", false), // required major negative, version major 0
        Arguments.of(-1, 0, "0.0", true));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// javaVersion == null -> NullPointerException on split()
        Arguments.of(0, 0, null, NullPointerException.class), // "." -> empty major/minor tokens
        Arguments.of(0, 0, ".", NumberFormatException.class), // "11." -> empty minor token
        Arguments.of(11, 0, "11.", NumberFormatException.class), // ".0" -> empty major token
        Arguments.of(0, 0, ".0", NumberFormatException.class), // leading whitespace
        Arguments.of(11, 0, " 11.0", NumberFormatException.class), // trailing whitespace
        Arguments.of(11, 0, "11.0 ", NumberFormatException.class), // major exceeds Integer.MAX_VALUE
        Arguments.of(0, 0, "2147483648.0", NumberFormatException.class), // minor exceeds Integer.MAX_VALUE
        Arguments.of(11, 0, "11.2147483648", NumberFormatException.class));
    }

    /**
     * Sets {@code SystemUtilities.JAVA_VERSION} to the supplied value.
     *
     * <p>The field is {@code private static final}.  This method uses reflection
     * to make it mutable for the duration of a test case.</p>
     *
     * @param value the new version string (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setJavaVersion(String value) throws Exception {
        Field field = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        field.setAccessible(true);
        // Remove the {@code final} modifier (required on many JDKs)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(null, value);
    }

    @Test
    void testIsJavaVersionAtLeast_WithLowerMajorVersion_ShouldReturnTrue() {
        // Anything with a major version less than the current one must be true.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0), "Expected true when requested major version is lower than the current JVM major version");
    }

    @Test
    void testIsJavaVersionAtLeast_WithEqualMajorAndLowerOrEqualMinor_ShouldReturnTrue() {
        // Same major, same minor → true
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor), "Expected true when both major and minor match the current JVM version");
        // Same major, lower minor → true (only if a minor version exists)
        if (currentMinor > 0) {
            assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor - 1), "Expected true when major matches and requested minor is lower than current");
        }
    }

    @Test
    void testIsJavaVersionAtLeast_WithEqualMajorAndHigherMinor_ShouldReturnFalse() {
        // Same major, higher minor → false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor + 1), "Expected false when major matches but requested minor is greater than current");
    }

    @Test
    void testIsJavaVersionAtLeast_WithHigherMajorVersion_ShouldReturnFalse() {
        // Any higher major version must be false.
        assertFalse(SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0), "Expected false when requested major version is higher than the current JVM major version");
    }

    @Test
    void testIsJavaVersionAtLeast_EdgeCases() {
        // Edge case: request version 0.0 – should always be true because any JVM version is >= 0.0
        assertTrue(SystemUtilities.isJavaVersionAtLeast(0, 0), "Expected true for version 0.0 regardless of the running JVM");
        // Edge case: request a very large version – should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(9999, 9999), "Expected false for an unrealistically large version number");
    }

    @Test
    void testConstructorIsPrivate() throws Exception {
        // Verify that the utility class cannot be instantiated directly.
        java.lang.reflect.Constructor<SystemUtilities> con = SystemUtilities.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(con.getModifiers()), "Constructor should be private");
        con.setAccessible(true);
        assertNotNull(con.newInstance(), "Even though the constructor is private, reflection should allow instantiation for test coverage");
    }

    @ParameterizedTest(name = "[{index}] JAVA_VERSION=\"{2}\" => isJavaVersionAtLeast({0},{1}) = {3}")
    @MethodSource("provideNormalCases")
    void testIsJavaVersionAtLeast_NormalCases(int major, int minor, String javaVersion, boolean expected) throws Exception {
        setJavaVersion(javaVersion);
        boolean actual = SystemUtilities.isJavaVersionAtLeast(major, minor);
        assertEquals(expected, actual, () -> String.format("Failed for JAVA_VERSION=\"%s\" with required %d.%d", javaVersion, major, minor));
    }

    @ParameterizedTest(name = "[{index}] JAVA_VERSION=\"{2}\" => isJavaVersionAtLeast({0},{1}) throws {3}")
    @MethodSource("provideExceptionCases")
    void testIsJavaVersionAtLeast_ExceptionCases(int major, int minor, String javaVersion, Class<? extends Throwable> expectedException) throws Exception {
        setJavaVersion(javaVersion);
        assertThrows(expectedException, () -> SystemUtilities.isJavaVersionAtLeast(major, minor), () -> String.format("Expected %s for JAVA_VERSION=\"%s\" with required %d.%d", expectedException.getSimpleName(), javaVersion, major, minor));
    }
}
