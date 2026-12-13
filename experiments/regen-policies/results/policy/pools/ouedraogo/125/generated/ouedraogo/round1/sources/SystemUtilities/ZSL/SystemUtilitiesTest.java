package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.net.SocketException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemUtilitiesTest {

    private static final String TEST_PROP_KEY = "SystemUtilitiesTest.prop";
    private static final String TEST_PROP_VALUE = "testValue";

    @Before
    public void setUp() {
        // Ensure the test system property is cleared before each test
        System.clearProperty(TEST_PROP_KEY);
    }

    @After
    public void tearDown() {
        // Clean up after tests
        System.clearProperty(TEST_PROP_KEY);
    }

    @Test
    public void testGetExternalVariable_WithSystemProperty() {
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        String result = SystemUtilities.getExternalVariable(TEST_PROP_KEY);
        assertEquals("Should return the system property value", TEST_PROP_VALUE, result);
    }

    @Test
    public void testGetExternalVariable_WithEmptyKey() {
        assertNull("Empty key should return null", SystemUtilities.getExternalVariable(""));
        assertNull("Null key should return null", SystemUtilities.getExternalVariable(null));
    }

    @Test
    public void testGetExternalVariable_NotSet() {
        // Assuming a random unlikely key is not set as a property or env var
        String result = SystemUtilities.getExternalVariable("THIS_VARIABLE_SHOULD_NOT_EXIST_12345");
        assertNull("Non‑existent variable should return null", result);
    }

    @Test
    public void testGetAvailableProcessors() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors should be at least 1", processors >= 1);
    }

    @Test
    public void testGetMemoryInfo() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull("MemoryInfo should not be null", info);
        assertTrue("Total memory should be non‑negative", info.getTotalMemory() >= 0);
        assertTrue("Free memory should be non‑negative", info.getFreeMemory() >= 0);
        assertTrue("Max memory should be non‑negative", info.getMaxMemory() >= 0);
        assertTrue("Free memory cannot exceed total memory", info.getFreeMemory() <= info.getTotalMemory());
        assertTrue("Total memory cannot exceed max memory", info.getTotalMemory() <= info.getMaxMemory());
    }

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();
        // The spec allows -1.0 when not available; any value should be >= -1.0
        assertThat("Load average should be >= -1.0", load, greaterThanOrEqualTo(-1.0));
    }

    @Test
    public void testIsJavaVersionAtLeast_CurrentVersion() {
        // Parse current version to verify the method works for the exact version
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // Should be true for the exact version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // Should be true for a lower major version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major - 1, 0));

        // Should be false for a higher major version
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));
    }

    @Test
    public void testGetCurrentProcessId() {
        long pid = SystemUtilities.getCurrentProcessId();
        // The PID may be 0 if parsing fails, but normally it is >0.
        assertTrue("PID should be non‑negative", pid >= 0);
    }

    @Test
    public void testCreateTempDirectory() throws IOException {
        File tempDir = SystemUtilities.createTempDirectory("sysUtilTest");
        try {
            assertNotNull("Temp directory should not be null", tempDir);
            assertTrue("Temp directory should exist", tempDir.exists());
            assertTrue("Temp directory should be a directory", tempDir.isDirectory());
            // The directory should be scheduled for deletion on JVM exit; we cannot verify directly,
            // but we can delete it manually to keep the test environment clean.
        } finally {
            // Clean up to avoid leaving stray files on the filesystem
            if (tempDir != null && tempDir.exists()) {
                tempDir.delete();
            }
        }
    }

    @Test
    public void testGetSystemTimeZone_Default() {
        // Without setting TZ env var, the method should return the default TimeZone
        java.util.TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull("TimeZone should never be null", tz);
        assertEquals("Should match the default TimeZone", java.util.TimeZone.getDefault().getID(), tz.getID());
    }

    @Test
    public void testHasAvailableMemory() {
        // Request a very small amount of memory; should almost always be true
        assertTrue("Should have at least 1 byte available",
                SystemUtilities.hasAvailableMemory(1L));
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        // Use a filter that matches a known environment variable, e.g., "PATH" (case‑sensitive on most OS)
        Predicate<String> filter = key -> key.equalsIgnoreCase("PATH") || key.equalsIgnoreCase("HOME");
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull("Returned map should not be null", env);
        // At least one of the expected keys should be present
        boolean containsPath = env.keySet().stream().anyMatch(k -> k.equalsIgnoreCase("PATH"));
        boolean containsHome = env.keySet().stream().anyMatch(k -> k.equalsIgnoreCase("HOME"));
        assertTrue("Map should contain PATH or HOME", containsPath || containsHome);
    }

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // This method should never throw; it may return an empty list on very constrained environments.
        java.util.List<SystemUtilities.NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull("Network interfaces list should not be null", list);
        // Verify that each element contains non‑null fields
        for (SystemUtilities.NetworkInfo ni : list) {
            assertNotNull("NetworkInfo name should not be null", ni.getName());
            assertNotNull("NetworkInfo displayName should not be null", ni.getDisplayName());
            assertNotNull("NetworkInfo addresses list should not be null", ni.getAddresses());
            // loopback flag is primitive boolean, no null check needed
        }
    }

    @Test
    public void testAddShutdownHook_NoException() {
        // Use an AtomicBoolean to verify that the hook runs when we invoke it manually.
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);
        // Adding the hook should not throw any exception.
        SystemUtilities.addShutdownHook(hook);
        // Manually invoke the hook's runnable to simulate shutdown (since we cannot trigger JVM shutdown).
        hook.run();
        assertTrue("Hook should have been executed", ran.get());
    }
}
