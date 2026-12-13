package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TestUtil_isReleaseMode_Test {

    private static final String PROP_NAME = "performRelease";

    /**
     * Holds the original value of the system property (if any) before a test runs.
     */
    private String originalValue;

    /**
     * Indicates whether the property was originally defined.
     */
    private boolean originalDefined;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the current state of the property so we can restore it later.
        originalValue = System.getProperty(PROP_NAME);
        originalDefined = originalValue != null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the property to its original state.
        if (originalDefined) {
            System.setProperty(PROP_NAME, originalValue);
        } else {
            System.clearProperty(PROP_NAME);
        }
    }

    /**
     * Provides a stream of arguments for the parameterized test above.
     */
    static Stream<Arguments> releaseModeProvider() {
        return Stream.of(// true (lower‑case) -> true
        Arguments.of("true", true), // TRUE (upper‑case) -> true (parseBoolean is case‑insensitive)
        Arguments.of("TRUE", true), // false (lower‑case) -> false
        Arguments.of("false", false), // non‑boolean string -> false
        Arguments.of("yes", false), // empty string -> false
        Arguments.of("", false));
    }

    @Test
    void whenPropertyIsTrue_isReleaseModeReturnsTrue() {
        System.setProperty(PROP_NAME, "true");
        assertTrue(TestUtil.isReleaseMode(), "isReleaseMode() should return true when system property 'performRelease' is set to \"true\"");
    }

    @Test
    void whenPropertyIsFalse_isReleaseModeReturnsFalse() {
        System.setProperty(PROP_NAME, "false");
        assertFalse(TestUtil.isReleaseMode(), "isReleaseMode() should return false when system property 'performRelease' is set to \"false\"");
    }

    @Test
    void whenPropertyIsMissing_isReleaseModeReturnsDefaultFalse() {
        System.clearProperty(PROP_NAME);
        assertFalse(TestUtil.isReleaseMode(), "isReleaseMode() should return false when system property '" + PROP_NAME + "' is not defined");
    }

    /**
     * Parameterized test covering all defined values for the {@code performRelease} property.
     * The expected result follows the contract of {@link Boolean#parseBoolean(String)}:
     * only the literal "true" (ignoring case) yields {@code true}; everything else yields {@code false}.
     */
    @ParameterizedTest(name = "Property value=''{0}'' => expected={1}")
    @MethodSource("releaseModeProvider")
    void whenPropertyIsSet_isReleaseModeReturnsExpected(String propertyValue, boolean expected) {
        System.setProperty(PROP_NAME, propertyValue);
        assertEquals(expected, TestUtil.isReleaseMode(), () -> "isReleaseMode() should return " + expected + " when system property '" + PROP_NAME + "' is set to \"" + propertyValue + "\"");
    }
}
