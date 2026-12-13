package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.net.SocketException;
import java.util.Map;
import java.util.List;
import java.util.TimeZone;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class SystemUtilitiesTest {

    private static final String TEST_PROP_KEY = "SystemUtilitiesTest.prop";
    private static final String TEST_PROP_VALUE = "testValue";

    @Before
    public void setUp() {
        // Ensure the test property is cleared before each test
        System.clearProperty(TEST_PROP_KEY);
    }

    @After
    public void tearDown() {
        // Clean up the test property after each test
        System.clearProperty(TEST_PROP_KEY);
    }

    /* -------------------------------------------------
     *  1. getExternalVariable
     * ------------------------------------------------- */
    @Test
    public void testGetExternalVariable_WithSystemProperty() {
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        String result = SystemUtilities.getExternalVariable(TEST_PROP_KEY);
        assertEquals(TEST_PROP_VALUE, result);
    }

    @Test
    public void testGetExternalVariable_NullOrEmptyKey() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    @Test
    public void testGetExternalVariable_KeyNotPresent() {
        // No system property nor environment variable with this name
        String result = SystemUtilities.getExternalVariable("NON_EXISTENT_VARIABLE_12345");
        assertNull(result);
    }

    /* -------------------------------------------------
     *  2. getAvailableProcessors
     * ------------------------------------------------- */
    @Test
    public void testGetAvailableProcessors_IsAtLeastOne() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Processors should be >= 1", processors >= 1);
    }

    /* -------------------------------------------------
     *  3. getMemoryInfo
     * ------------------------------------------------- */
    @Test
    public void testGetMemoryInfo_ValuesAreConsistent() {
        SystemUtilities.MemoryInfo mi = SystemUtilities.getMemoryInfo();
        assertNotNull(mi);
        assertTrue(mi.getTotalMemory() >= 0);
        assertTrue(mi.getFreeMemory() >= 0);
        assertTrue(mi.getMaxMemory() >= 0);
        assertTrue("Total memory should be >= free memory", mi.getTotalMemory() >= mi.getFreeMemory());
    }

    /* -------------------------------------------------
     *  4. getSystemLoadAverage
     * ------------------------------------------------- */
    @Test
    public void testGetSystemLoadAverage_ValidRangeOrMinusOne() {
        double load = SystemUtilities.getSystemLoadAverage();
        assertTrue("Load average should be -1.0 (unsupported) or >= 0.0",
                load == -1.0 || load >= 0.0);
    }

    /* -------------------------------------------------
     *  5. isJavaVersionAtLeast
     * ------------------------------------------------- */
    @Test
    public void testIsJavaVersionAtLeast_VariousScenarios() {
        // Parse the current version once
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int curMajor = Integer.parseInt(parts[0]);
        int curMinor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // Same version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(curMajor, curMinor));

        // Lower major version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(curMajor - 1, 0));

        // Higher major version (should be false)
        assertFalse(SystemUtilities.isJavaVersionAtLeast(curMajor + 1, 0));

        // Same major, lower minor
        assertTrue(SystemUtilities.isJavaVersionAtLeast(curMajor, curMinor - 1));

        // Same major, higher minor (should be false)
        assertFalse(SystemUtilities.isJavaVersionAtLeast(curMajor, curMinor + 1));
    }

    /* -------------------------------------------------
     *  6. getCurrentProcessId
     * ------------------------------------------------- */
    @Test
    public void testGetCurrentProcessId_NonNegative() {
        long pid = SystemUtilities.getCurrentProcessId();
        assertTrue("PID should be >= 0", pid >= 0);
    }

    /* -------------------------------------------------
     *  7. createTempDirectory
     * ------------------------------------------------- */
    @Test
    public void testCreateTempDirectory_CreatesDirectory() throws IOException {
        String prefix = "sysUtilTestDir_";
        File tempDir = SystemUtilities.createTempDirectory(prefix);
        try {
            assertTrue("Temp directory should exist", tempDir.exists());
            assertTrue("Temp directory should be a directory", tempDir.isDirectory());
            assertTrue("Directory name should start with prefix", tempDir.getName().startsWith(prefix));
        } finally {
            // Clean up manually (deleteOnExit may not run in the test VM)
            if (tempDir != null && tempDir.exists()) {
                tempDir.delete();
            }
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCreateTempDirectory_NullPrefix_ThrowsException() throws IOException {
        SystemUtilities.createTempDirectory(null);
    }

    /* -------------------------------------------------
     *  8. getSystemTimeZone
     * ------------------------------------------------- */
    @Test
    public void testGetSystemTimeZone_ReturnsNonNull() {
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        // When TZ env var is not set, it should equal the default timezone
        String envTz = System.getenv("TZ");
        if (envTz == null) {
            assertEquals(TimeZone.getDefault().getID(), tz.getID());
        }
    }

    /* -------------------------------------------------
     *  9. hasAvailableMemory
     * ------------------------------------------------- */
    @Test
    public void testHasAvailableMemory_EdgeCases() {
        // 0 bytes required should always be true
        assertTrue(SystemUtilities.hasAvailableMemory(0));

        // Request exactly the free memory -> true
        long free = SystemUtilities.getMemoryInfo().getFreeMemory();
        assertTrue(SystemUtilities.hasAvailableMemory(free));

        // Request more than free memory -> false
        assertFalse(SystemUtilities.hasAvailableMemory(free + 1));
    }

    /* -------------------------------------------------
     * 10. getEnvironmentVariables
     * ------------------------------------------------- */
    @Test
    public void testGetEnvironmentVariables_NoFilter_ReturnsAll() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(all);
        assertEquals(System.getenv().size(), all.size());
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        // Filter for variables that start with "JAVA"
        Predicate<String> javaFilter = key -> key != null && key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(javaFilter);
        assertNotNull(filtered);
        for (String key : filtered.keySet()) {
            assertTrue("Key should start with JAVA", key.startsWith("JAVA"));
        }
    }

    /* -------------------------------------------------
     * 11. getNetworkInterfaces
     * ------------------------------------------------- */
    @Test
    public void testGetNetworkInterfaces_ReturnsList() throws SocketException {
        List<SystemUtilities.NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull(list);
        // The list may be empty on some environments; just verify the contents if present
        for (SystemUtilities.NetworkInfo ni : list) {
            assertNotNull(ni.getName());
            assertNotNull(ni.getDisplayName());
            assertNotNull(ni.getAddresses());
        }
    }

    /* -------------------------------------------------
     * 12. addShutdownHook
     * ------------------------------------------------- */
    @Test
    public void testAddShutdownHook_WithRunnable_DoesNotThrow() {
        final boolean[] ran = {false};
        Runnable hook = () -> ran[0] = true;
        SystemUtilities.addShutdownHook(hook);
        // The hook will run only on JVM shutdown; we just verify that registration does not throw
        assertFalse(ran[0]); // Should still be false at this point
    }

    @Test
    public void testAddShutdownHook_WithNullRunnable_DoesNotThrow() {
        // Passing null should not cause immediate exceptions; the internal thread will handle NPE safely.
        SystemUtilities.addShutdownHook(null);
        // No assertion needed – the test passes if no exception is thrown during registration.
    }
}
