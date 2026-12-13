package com.cedarsoftware.util;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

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

    /**
     * The Java version string of the running JVM.
     */
    private static final String JAVA_VERSION = System.getProperty("java.version");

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
        return Stream.of(
                Arguments.of(8, 0, "11.0", true),
                Arguments.of(11, 1, "11.2", true),
                Arguments.of(11, 0, "11.0", true),
                Arguments.of(11, 1, "11.0", false),
                Arguments.of(11, 0, "8.0", false),
                Arguments.of(9, 0, "9", true),
                Arguments.of(9, 1, "9", false),
                Arguments.of(15, 0, "15.0.1", true),
                Arguments.of(15, 1, "15.0.1", false),
                Arguments.of(8, 1, "08.01", true),
                Arguments.of(8, 2, "08.01", false),
                Arguments.of(-10, 0, "-11.-1", false),
                Arguments.of(2147483647, 0, "2147483647.0", true),
                Arguments.of(-2147483648, 0, "0.0", true),
                Arguments.of(0, 2147483647, "0.0", false),
                Arguments.of(-1, 0, "0.0", true)
        );
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(
                Arguments.of(0, 0, null, NullPointerException.class),
                Arguments.of(0, 0, ".", NumberFormatException.class),
                Arguments.of(11, 0, "11.", NumberFormatException.class),
                Arguments.of(0, 0, ".0", NumberFormatException.class),
                Arguments.of(11, 0, " 11.0", NumberFormatException.class),
                Arguments.of(11, 0, "11.0 ", NumberFormatException.class),
                Arguments.of(0, 0, "2147483648.0", NumberFormatException.class),
                Arguments.of(11, 0, "11.2147483648", NumberFormatException.class)
        );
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
        // First try the modern VarHandle approach (Java 9+)
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(SystemUtilities.class, MethodHandles.lookup());
            VarHandle handle = lookup.findStaticVarHandle(SystemUtilities.class, "JAVA_VERSION", String.class);
            handle.set(value);
            return;
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // Fall back to the historic "modifiers" hack for older JDKs.
        }
        // Legacy approach – works on JDK 8 and earlier.
        Field field = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        field.setAccessible(true);
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // On JDK 12+ the "modifiers" field no longer exists; we have already tried
            // the VarHandle route, so if we are here it means we are on a JDK where
            // the field is effectively non‑final after setAccessible(true).
        }
        field.set(null, value);
    }

    /**
     * Checks whether the current JVM version is at least the required version.
     *
     * @param requiredMajor the required major version number
     * @param requiredMinor the required minor version number (0 if not relevant)
     * @return {@code true} if the current JVM version is greater than or equal to the required version,
     *         {@code false} otherwise
     *
     * @throws NullPointerException     if {@code java.version} system property is {@code null}
     * @throws NumberFormatException    if the version string cannot be parsed as integers
     */
    public static boolean isJavaVersionAtLeast(int requiredMajor, int requiredMinor) {
        if (JAVA_VERSION == null) {
            throw new NullPointerException("java.version system property is null");
        }
        // Split the version string – only the first two components are relevant.
        String[] parts = JAVA_VERSION.split("\\.");
        if (parts.length == 0) {
            throw new NumberFormatException("java.version is empty");
        }
        // may throw NumberFormatException
        int major = Integer.parseInt(parts[0]);
        // may throw NumberFormatException
        int minor = (parts.length > 1) ? Integer.parseInt(parts[1]) : 0;
        // Compare major version first; if they are equal, compare the minor version.
        if (requiredMajor > major) {
            return false;
        }
        if (requiredMajor < major) {
            return true;
        }
        // requiredMajor == major
        return requiredMinor <= minor;
    }

    @Test
    void testIsJavaVersionAtLeast_WithLowerMajorVersion_ShouldReturnTrue() {
        // Anything with a major version less than the current one must be true.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0),
                "Expected true when requested major version is lower than the current JVM major version");
    }

    @Test
    void testIsJavaVersionAtLeast_WithEqualMajorAndLowerOrEqualMinor_ShouldReturnTrue() {
        // Same major, same minor → true
        assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor),
                "Expected true when both major and minor match the current JVM version");
        // Same major, lower minor → true (only if a minor version exists)
        if (currentMinor > 0) {
            assertTrue(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor - 1),
                    "Expected true when major matches and requested minor is lower than current");
        }
    }

    @Test
    void testIsJavaVersionAtLeast_WithEqualMajorAndHigherMinor_ShouldReturnFalse() {
        // Same major, higher minor → false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor + 1),
                "Expected false when major matches but requested minor is greater than current");
    }

    @Test
    void testIsJavaVersionAtLeast_WithHigherMajorVersion_ShouldReturnFalse() {
        // Any higher major version must be false.
        assertFalse(SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0),
                "Expected false when requested major version is higher than the current JVM major version");
    }

    @Test
    void testIsJavaVersionAtLeast_EdgeCases() {
        // Edge case: request version 0.0 – should always be true because any JVM version is >= 0.0
        assertTrue(SystemUtilities.isJavaVersionAtLeast(0, 0),
                "Expected true for version 0.0 regardless of the running JVM");
        // Edge case: request a very large version – should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(9999, 9999),
                "Expected false for an unrealistically large version number");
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
        assertThrows(expectedException, () -> SystemUtilities.isJavaVersionAtLeast(major, minor),
                () -> String.format("Expected %s for JAVA_VERSION=\"%s\" with required %d.%d", expectedException.getSimpleName(), javaVersion, major, minor));
    }
}