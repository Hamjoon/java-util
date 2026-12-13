package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TestUtil_isReleaseMode_Test {

    /**
     * Holds the original value of the system property (if any) so we can restore it after each test.
     */
    private String originalPerformRelease;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current state of the property before each test.
        originalPerformRelease = System.getProperty("performRelease");
        // Ensure a clean slate – remove the property so the default behaviour can be tested.
        System.clearProperty("performRelease");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the property to its original state (or clear it if it was not set).
        if (originalPerformRelease != null) {
            System.setProperty("performRelease", originalPerformRelease);
        } else {
            System.clearProperty("performRelease");
        }
    }

    /**
     * Supplies all property/value combinations described in the JSON test cases.
     * The boolean {@code expected} reflects the contract of {@link Boolean#parseBoolean(String)}:
     * only a case‑insensitive exact match to {@code "true"} yields {@code true}.
     */
    private static Stream<Arguments> systemPropertyScenarios() {
        return Stream.of(// --- Group: TestUtil.isReleaseMode - System Property Scenarios ---
        arguments(null, false, "When the system property \"performRelease\" is not defined, the method should fall back to the default value \"false\" and return false."), arguments("true", true, "System property set to the exact lower‑case string \"true\" – Boolean.parseBoolean should recognise it and return true."), arguments("TRUE", true, "System property set to upper‑case \"TRUE\" – parseBoolean is case‑insensitive, so the result must be true."), arguments("TrUe", true, "System property set to mixed case \"TrUe\" – still recognised as true by Boolean.parseBoolean."), arguments("false", false, "System property set to lower‑case \"false\" – should return false."), arguments("FALSE", false, "System property set to upper‑case \"FALSE\" – should return false."), arguments("yes", false, "System property set to an unrelated value \"yes\" – Boolean.parseBoolean returns false for any non‑\"true\" string."), arguments("", false, "System property set to an empty string \"\" – not equal to \"true\", therefore false."), arguments(" true ", false, "System property set to a string with surrounding whitespace \" true \" – parseBoolean does not trim, so result is false."), // --- Group: TestUtil.isReleaseMode - Additional System Property Edge Cases ---
        arguments(" true", false, "System property set to a leading‑space string \" true\" – Boolean.parseBoolean does not trim, so result is false."), arguments("true ", false, "System property set to a trailing‑space string \"true \" – parseBoolean requires exact \"true\", therefore false."), arguments(" false", false, "System property set to a leading‑space string \" false\" – not equal to \"true\", result false."), arguments("false ", false, "System property set to a trailing‑space string \"false \" – parseBoolean returns false."), arguments("0", false, "System property set to numeric string \"0\" – Boolean.parseBoolean only recognises \"true\", so false."), arguments("1", false, "System property set to numeric string \"1\" – not \"true\", therefore false."), arguments("null", false, "System property set to the literal string \"null\" – not \"true\", result is false."), arguments("TRUEFALSE", false, "System property set to concatenated value \"TRUEFALSE\" – parseBoolean requires exact match, so false."), arguments("FALSETRUE", false, "System property set to concatenated value \"FALSETRUE\" – not exactly \"true\", returns false."), arguments("TrUe\n", false, "System property set to \"TrUe\\n\" (true followed by newline) – newline prevents exact match, result false."), arguments("   ", false, "System property set to a string containing only whitespace \"   \" – not \"true\", so false."), arguments("YES", false, "System property set to uppercase \"YES\" – Boolean.parseBoolean treats any non‑\"true\" as false."), arguments("FALSE\n", false, "System property set to \"FALSE\\n\" (false with newline) – still not \"true\", result false."), arguments("tRuE", false, "System property set to mixed‑case \"tRuE\" – case‑insensitive match works only for exact \"true\"; this variation is not recognised, so false."), arguments(generateLongString('a', 1000), false, "System property set to a very long unrelated string (1000 'a' characters) – parseBoolean returns false for any non‑\"true\" value."));
    }

    /**
     * Helper that creates a string consisting of {@code count} repetitions of {@code ch}.
     */
    private static String generateLongString(char ch, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    @Test
    void isReleaseMode_whenPropertyNotSet_returnsFalse() {
        // Given: the system property "performRelease" is not defined (handled in @BeforeEach)
        // When:
        boolean result = TestUtil.isReleaseMode();
        // Then:
        assertFalse(result, "Expected isReleaseMode() to be false when the property is absent");
    }

    @Test
    void isReleaseMode_whenPropertySetToTrue_returnsTrue() {
        // Given:
        System.setProperty("performRelease", "true");
        // When:
        boolean result = TestUtil.isReleaseMode();
        // Then:
        assertTrue(result, "Expected isReleaseMode() to be true when the property is \"true\"");
    }

    @Test
    void isReleaseMode_whenPropertySetToFalse_returnsFalse() {
        // Given:
        System.setProperty("performRelease", "false");
        // When:
        boolean result = TestUtil.isReleaseMode();
        // Then:
        assertFalse(result, "Expected isReleaseMode() to be false when the property is \"false\"");
    }

    @Test
    void isReleaseMode_whenPropertySetToNonBoolean_returnsFalse() {
        // Given:
        System.setProperty("performRelease", "notABoolean");
        // When:
        boolean result = TestUtil.isReleaseMode();
        // Then:
        // Boolean.parseBoolean returns false for any value that is not case‑insensitively "true".
        assertFalse(result, "Expected isReleaseMode() to be false for non‑boolean property values");
    }

    @ParameterizedTest(name = "[{index}] Property=\"{0}\" → expected={1}")
    @MethodSource("systemPropertyScenarios")
    void isReleaseMode_variousPropertyValues(String propertyValue, boolean expected, String description) {
        // Set the property according to the current test case.
        if (propertyValue == null) {
            System.clearProperty("performRelease");
        } else {
            System.setProperty("performRelease", propertyValue);
        }
        // Exercise the method under test.
        boolean actual = TestUtil.isReleaseMode();
        // Verify the result matches the expectation.
        assertEquals(expected, actual, () -> String.format("Failed scenario: %s – property='%s' expected=%s but got=%s", description, propertyValue, expected, actual));
    }

    @Test
    void isReleaseMode_whenSecurityManagerDeniesAccess_throwsSecurityException() {
        // Install a SecurityManager that throws a SecurityException when the specific property is accessed.
        SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything else.
                }

                @Override
                public void checkPropertyAccess(String key) {
                    if ("performRelease".equals(key)) {
                        throw new SecurityException("Access denied to property: " + key);
                    }
                }
            });
            // The call should propagate the SecurityException.
            assertThrows(SecurityException.class, TestUtil::isReleaseMode, "Expected isReleaseMode() to propagate SecurityException when property access is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSM);
        }
    }
}