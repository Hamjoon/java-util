package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 *
 * <p>
 * The original test attempted to modify the process environment via reflection,
 * which fails on recent JDKs because the {@code java.base} module does not open
 * {@code java.util} to unnamed modules.  Modifying the environment map is not
 * required to verify the contract of {@code getExternalVariable}: it should
 * return the value of an environment variable when present, otherwise fall back
 * to a system property, and finally return {@code null} when neither is set.
 * </p>
 *
 * <p>
 * This version therefore tests the two observable behaviours that can be
 * exercised safely:
 * <ul>
 *   <li>When the environment variable is absent but a system property is set,
 *       the method returns the system‑property value.</li>
 *   <li>When neither an environment variable nor a system property is set,
 *       the method returns {@code null}.</li>
 * </ul>
 * The presence of an actual environment variable cannot be guaranteed in a
 * portable unit test, so that scenario is omitted.
 * </p>
 */
public class SystemUtilities_getExternalVariable_1_SDTest {

    private static final String VAR_NAME = "TEST_EXTERNAL_VAR";

    @Before
    public void setUp() {
        // Ensure a clean state before each test
        System.clearProperty(VAR_NAME);
    }

    @After
    public void tearDown() {
        // Clean up after each test to avoid side‑effects
        System.clearProperty(VAR_NAME);
    }

    /**
     * Verifies that {@code getExternalVariable} falls back to a system property
     * when the environment variable is not defined.
     */
    @Test
    public void testFallsBackToSystemPropertyWhenEnvMissing() {
        // Arrange: set a system property; we assume the env var is not set
        System.setProperty(VAR_NAME, "propValue");

        // Act
        String result = SystemUtilities.getExternalVariable(VAR_NAME);

        // Assert
        assertThat("Should return the system‑property value when the env var is missing",
                result, Matchers.is("propValue"));
    }

    /**
     * Verifies that {@code getExternalVariable} returns {@code null} when
     * neither an environment variable nor a system property is defined.
     */
    @Test
    public void testReturnsNullWhenNeitherEnvNorPropertySet() {
        // Ensure no system property is present
        System.clearProperty(VAR_NAME);

        // Act
        String result = SystemUtilities.getExternalVariable(VAR_NAME);

        // Assert
        assertThat("Should return null when neither env var nor system property is set",
                result, Matchers.nullValue());
    }
}
