package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import com.cedarsoftware.util.SystemUtilities.ProcessResult;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.net.SocketException;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;
import java.util.List;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemUtilitiesTest {

    // ----------------------------------------------------------------------
    // Helper methods for tests
    // ----------------------------------------------------------------------
    private static String getCurrentJavaVersion() {
        return System.getProperty("java.version");
    }

    private static int[] parseJavaVersion(String version) {
        String[] parts = version.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        return new int[]{major, minor};
    }

    // ----------------------------------------------------------------------
    // 1. Tests for getExternalVariable
    // ----------------------------------------------------------------------
    @Test
    public void testGetExternalVariable_NullOrEmpty() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    @Test
    public void testGetExternalVariable_PropertyPrecedence() {
        String key = "SystemUtilitiesTestProp";
        String propValue = "propValue";
        String envValue = "envValue";

        // Ensure the env variable is *not* set (we cannot guarantee, but we choose a very unlikely name)
        // Set a system property – this should be returned even if an env var with the same name existed.
        System.setProperty(key, propValue);
        try {
            assertEquals(propValue, SystemUtilities.getExternalVariable(key));
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testGetExternalVariable_FallbackToEnv() {
        // Choose a variable that is very likely to exist in the environment (e.g., "PATH").
        // If it does not exist, the test will still pass because the method should return null.
        String key = "PATH";
        // Clear any system property with this name to force env lookup.
        System.clearProperty(key);
        String result = SystemUtilities.getExternalVariable(key);
        // The result is either null (env not defined) or non‑empty string.
        if (result != null) {
            assertFalse(result.isEmpty());
        }
    }

    // ----------------------------------------------------------------------
    // 2. Tests for getAvailableProcessors
    // ----------------------------------------------------------------------
    @Test
    public void testGetAvailableProcessors_IsPositive() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors should be >= 1", processors >= 1);
    }

    // ----------------------------------------------------------------------
    // 3. Tests for getMemoryInfo
    // ----------------------------------------------------------------------
    @Test
    public void testGetMemoryInfo_ValuesAreNonNegative() {
        MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertThat(info.getTotalMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getFreeMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getMaxMemory(), greaterThanOrEqualTo(0L));
    }

    // ----------------------------------------------------------------------
    // 4. Tests for getSystemLoadAverage
    // ----------------------------------------------------------------------
    @Test
    public void testGetSystemLoadAverage_Range() {
        double load = SystemUtilities.getSystemLoadAverage();
        // According to the Javadoc the method returns -1.0 if not available.
        assertTrue("Load average should be -1.0 or non‑negative", load == -1.0 || load >= 0.0);
    }

    // ----------------------------------------------------------------------
    // 5. Tests for isJavaVersionAtLeast
    // ----------------------------------------------------------------------
    @Test
    public void testIsJavaVersionAtLeast_CurrentVersion() {
        String version = getCurrentJavaVersion();
        int[] parsed = parseJavaVersion(version);
        // The method should return true when we ask for the exact version.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(parsed[0], parsed[1]));
        // Asking for a lower major version must also be true.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(parsed[0] - 1, 0));
        // Asking for a higher major version must be false.
        assertFalse(SystemUtilities.isJavaVersionAtLeast(parsed[0] + 1, 0));
    }

    // ----------------------------------------------------------------------
    // 6. Tests for currentJdkMajorVersion
    // ----------------------------------------------------------------------
    @Test
    public void testCurrentJdkMajorVersion_ParsesSpecificationVersion() {
        String spec = System.getProperty("java.specification.version"); // e.g., "1.8" or "17"
        int expected = spec.startsWith("1.") ? Integer.parseInt(spec.substring(2)) : Integer.parseInt(spec);
        assertEquals(expected, SystemUtilities.currentJdkMajorVersion());
    }

    // ----------------------------------------------------------------------
    // 7. Tests for getCurrentProcessId
    // ----------------------------------------------------------------------
    @Test
    public void testGetCurrentProcessId_NonNegative() {
        long pid = SystemUtilities.getCurrentProcessId();
        assertTrue("PID should be >= 0", pid >= 0);
    }

    // ----------------------------------------------------------------------
    // 8. Tests for createTempDirectory
    // ----------------------------------------------------------------------
    @Test
    public void testCreateTempDirectory_Success() throws IOException {
        String prefix = "sysutilstest-";
        File dir = SystemUtilities.createTempDirectory(prefix);
        try {
            assertNotNull(dir);
            assertTrue(dir.isDirectory());
            assertTrue(dir.getName().startsWith(prefix));
            // The directory should exist on the file system.
            assertTrue(dir.exists());
        } finally {
            // Cleanup manually – deleteOnExit is scheduled but we don't want leftover dirs during test runs.
            if (dir != null && dir.exists()) {
                dir.delete();
            }
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCreateTempDirectory_NullPrefix() throws IOException {
        SystemUtilities.createTempDirectory(null);
    }

    // ----------------------------------------------------------------------
    // 9. Tests for getSystemTimeZone
    // ----------------------------------------------------------------------
    @Test
    public void testGetSystemTimeZone_DefaultWhenNoTZEnv() {
        // We cannot reliably modify the process environment, so we just verify that a non‑null TimeZone is returned.
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
    }

    // ----------------------------------------------------------------------
    // 10. Tests for hasAvailableMemory
    // ----------------------------------------------------------------------
    @Test
    public void testHasAvailableMemory_ZeroBytes() {
        assertTrue(SystemUtilities.hasAvailableMemory(0));
    }

    @Test
    public void testHasAvailableMemory_UnreasonableAmount() {
        // Ask for a huge amount of memory that is certainly not free.
        long huge = Long.MAX_VALUE / 2;
        // The method should safely return false (or true if free memory is absurdly large, which is unlikely).
        boolean result = SystemUtilities.hasAvailableMemory(huge);
        // No assertion about true/false; we just ensure the method does not throw.
        assertNotNull(result);
    }

    // ----------------------------------------------------------------------
    // 11. Tests for getEnvironmentVariables
    // ----------------------------------------------------------------------
    @Test
    public void testGetEnvironmentVariables_NoFilter() {
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(env);
        // The map should contain at least one entry on any normal system.
        assertFalse(env.isEmpty());
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        // Filter for a key that is almost certainly present – e.g., "PATH" on Unix/Windows.
        Predicate<String> filter = key -> "PATH".equals(key);
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(env);
        // The map should contain either zero (if PATH is not defined) or one entry.
        assertTrue(env.size() <= 1);
        if (!env.isEmpty()) {
            assertEquals("PATH", env.keySet().iterator().next());
        }
    }

    // ----------------------------------------------------------------------
    // 12. Tests for getNetworkInterfaces
    // ----------------------------------------------------------------------
    @Test
    public void testGetNetworkInterfaces_NoException() throws SocketException {
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();
        assertNotNull(interfaces);
        // The list may be empty on very constrained environments; just ensure no NPEs.
        for (NetworkInfo ni : interfaces) {
            assertNotNull(ni.getName());
            assertNotNull(ni.getDisplayName());
            assertNotNull(ni.getAddresses());
            // Loopback flag is a boolean – just ensure we can read it.
            assertNotNull(ni.isLoopback());
        }
    }

    // ----------------------------------------------------------------------
    // 13. Tests for addShutdownHook
    // ----------------------------------------------------------------------
    @Test
    public void testAddShutdownHook_RegistersHookWithoutException() {
        // Use a flag that will be set when the hook runs.
        final boolean[] ran = {false};
        Runnable hook = () -> ran[0] = true;

        // Register the hook. The JVM will execute it on shutdown – we cannot wait for that in a unit test.
        // The purpose of this test is simply to verify that registration does not throw.
        SystemUtilities.addShutdownHook(hook);
        assertFalse("Hook should not have run yet", ran[0]);
    }

    // ----------------------------------------------------------------------
    // 14. Tests for inner classes constructors and getters (sanity checks)
    // ----------------------------------------------------------------------
    @Test
    public void testMemoryInfo_ConstructorAndGetters() {
        MemoryInfo mi = new MemoryInfo(100L, 50L, 200L);
        assertEquals(100L, mi.getTotalMemory());
        assertEquals(50L, mi.getFreeMemory());
        assertEquals(200L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfo_ConstructorAndGetters() throws Exception {
        List<java.net.InetAddress> addrs = Collections.singletonList(java.net.InetAddress.getByName("127.0.0.1"));
        NetworkInfo ni = new NetworkInfo("lo", "Loopback", addrs, true);
        assertEquals("lo", ni.getName());
        assertEquals("Loopback", ni.getDisplayName());
        assertEquals(addrs, ni.getAddresses());
        assertTrue(ni.isLoopback());
    }

    @Test
    public void testProcessResult_ConstructorAndGetters() {
        ProcessResult pr = new ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
