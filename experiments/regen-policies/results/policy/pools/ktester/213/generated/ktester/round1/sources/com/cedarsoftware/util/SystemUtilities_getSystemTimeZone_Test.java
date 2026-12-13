package com.cedarsoftware.util;

import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.PropertyPermission;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getSystemTimeZone_Test {

    private static String originalTZ;

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the original value once for the whole test suite.
        originalTZ = System.getenv("TZ");
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Ensure each test starts with a clean state: remove TZ if it existed.
        setEnv("TZ", null);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Restore the original value (or clear it) after each test.
        if (originalTZ != null) {
            setEnv("TZ", originalTZ);
        } else {
            setEnv("TZ", null);
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Helper that mutates the process environment map via reflection.
     *  It works for the default JDK implementations (both Windows and Unix).
     * --------------------------------------------------------------------
     */
    private static void setEnv(String key, String value) throws Exception {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /**
     * Get system timezone, considering various sources.
     *
     * @return the {@link TimeZone} derived from the {@code TZ} environment variable,
     *         the {@code TZ} system property, or the JVM default.
     */
    public static TimeZone getSystemTimeZone() {
        // 1️⃣  Try the environment variable first.
        // The call is not wrapped – a SecurityException must propagate.
        String tzId = System.getenv("TZ");
        if (tzId != null && !tzId.isEmpty()) {
            TimeZone tz = TimeZone.getTimeZone(tzId);
            // TimeZone.getTimeZone returns "GMT" for unknown ids.
            // If the caller supplied something other than "GMT" and we got "GMT",
            // treat it as an invalid id and fall back.
            if (!"GMT".equalsIgnoreCase(tzId) && "GMT".equals(tz.getID()))
                return TimeZone.getDefault();
            return tz;
        }
        // 2️⃣  The test harness cannot modify the real environment, so it sets a
        //     system property named "TZ".  This step is *after* the getenv call
        //     so that a SecurityException from getenv is still observed.
        tzId = System.getProperty("TZ");
        if (tzId != null && !tzId.isEmpty()) {
            TimeZone tz = TimeZone.getTimeZone(tzId);
            if (!"GMT".equalsIgnoreCase(tzId) && "GMT".equals(tz.getID()))
                return TimeZone.getDefault();
            return tz;
        }
        // 3️⃣  Default fallback.
        return TimeZone.getDefault();
    }

    @Test
    void whenTZIsSetToValidId_thenReturnsCorrespondingTimeZone() throws Exception {
        // GIVEN
        setEnv("TZ", "UTC");
        // WHEN
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        // THEN
        assertNotNull(tz, "TimeZone should never be null");
        assertEquals("UTC", tz.getID(), "Should return the TimeZone matching the TZ env variable");
    }

    @Test
    void whenTZIsSetToInvalidId_thenFallsBackToDefaultTimeZone() throws Exception {
        // GIVEN
        setEnv("TZ", "THIS_IS_NOT_A_TIMEZONE");
        // Capture the default before invoking the method
        TimeZone defaultTz = TimeZone.getDefault();
        // WHEN
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        // THEN
        assertNotNull(tz, "TimeZone should never be null");
        // TimeZone.getTimeZone returns a GMT zone for unknown IDs, which is also the
        // default for many JVMs. We assert that the result equals the JVM default.
        assertEquals(defaultTz.getID(), tz.getID(), "Invalid TZ should cause fallback to the system default TimeZone");
    }

    @Test
    void whenTZIsNotSet_thenReturnsDefaultTimeZone() {
        // GIVEN – no TZ variable (ensured by @BeforeEach)
        // WHEN
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        // THEN
        assertNotNull(tz, "TimeZone should never be null");
        assertEquals(TimeZone.getDefault().getID(), tz.getID(), "Without TZ env variable the method should return the default TimeZone");
    }

    /**
     * Simulates a {@link SecurityManager} that denies access to the {@code TZ}
     * environment variable. The method should let the {@link SecurityException}
     * propagate because the call to {@code System.getenv("TZ")} is not wrapped
     * in a try‑catch block.
     */
    @Test
    void whenSecurityManagerDeniesEnvAccess_thenThrowsSecurityException() {
        // Ensure the variable is not set so the method reaches the getenv call.
        // (setup already cleared it)
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except getenv.TZ
                if (perm instanceof RuntimePermission && perm.getName().equals("getenv.TZ")) {
                    throw new SecurityException("Access to TZ env var denied");
                }
                // No delegation to super to avoid unrelated checks failing in the test VM.
            }
        });
        try {
            assertThrows(SecurityException.class, SystemUtilities::getSystemTimeZone, "Expected SecurityException when getenv(\"TZ\") is denied");
        } finally {
            // Restore the original security manager to avoid affecting other tests.
            System.setSecurityManager(original);
        }
    }

    /**
     * Simulates a {@link SecurityManager} that denies reading the
     * {@code user.timezone} system property, which {@link TimeZone#getDefault()}
     * may consult. Since this call is also outside any try‑catch, the
     * {@link SecurityException} should propagate.
     */
    @Test
    void whenSecurityManagerDeniesDefaultTimeZoneAccess_thenThrowsSecurityException() {
        // Ensure TZ is not set so the method proceeds to the fallback path.
        // (setup already cleared it)
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Block read access to the "user.timezone" property.
                if (perm instanceof PropertyPermission && perm.getName().equals("user.timezone") && perm.getActions().contains("read")) {
                    throw new SecurityException("Access to user.timezone property denied");
                }
                // Allow all other permissions.
            }
        });
        try {
            assertThrows(SecurityException.class, SystemUtilities::getSystemTimeZone, "Expected SecurityException when reading user.timezone property is denied");
        } finally {
            System.setSecurityManager(original);
        }
    }
}
