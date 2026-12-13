package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import com.cedarsoftware.util.SystemUtilities.ProcessResult;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class SystemUtilitiesTest {

    // ----------------------------------------------------------------------
    // getExternalVariable
    // ----------------------------------------------------------------------
    @Test
    public void testGetExternalVariable_UsesSystemPropertyWhenEnvMissing() {
        String key = "SystemUtilitiesTestVar";
        String value = "propValue";

        // Ensure no environment variable with this name (most OSes won't have it)
        // Set a system property instead.
        System.setProperty(key, value);
        try {
            assertEquals(value, SystemUtilities.getExternalVariable(key));
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testGetExternalVariable_ReturnsNullWhenNeitherSet() {
        String key = "CompletelyNonExistentVar12345";
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    @Test
    public void testGetExternalVariable_ReturnsNullForEmptyKey() {
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable(null));
    }

    // ----------------------------------------------------------------------
    // getAvailableProcessors
    // ----------------------------------------------------------------------
    @Test
    public void testGetAvailableProcessors() {
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        int utilProcessors = SystemUtilities.getAvailableProcessors();
        assertEquals(Math.max(1, runtimeProcessors), utilProcessors);
    }

    // ----------------------------------------------------------------------
    // getMemoryInfo
    // ----------------------------------------------------------------------
    @Test
    public void testGetMemoryInfoMatchesRuntime() {
        Runtime rt = Runtime.getRuntime();
        MemoryInfo info = SystemUtilities.getMemoryInfo();

        assertEquals(rt.totalMemory(), info.getTotalMemory());
        assertEquals(rt.freeMemory(),  info.getFreeMemory());
        assertEquals(rt.maxMemory(),   info.getMaxMemory());
    }

    // ----------------------------------------------------------------------
    // getSystemLoadAverage
    // ----------------------------------------------------------------------
    @Test
    public void testGetSystemLoadAverage() {
        double expected = ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
        double actual   = SystemUtilities.getSystemLoadAverage();
        assertEquals(expected, actual, 0.0);
    }

    // ----------------------------------------------------------------------
    // isJavaVersionAtLeast
    // ----------------------------------------------------------------------
    @Test
    public void testIsJavaVersionAtLeast() {
        // Derive the current version from the same logic that the class uses
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // Should be true for the exact version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // Should be true for a lower version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major - 1, 0));

        // Should be false for a higher major version
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));

        // If major equal, but minor higher, should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major, minor + 1));
    }

    // ----------------------------------------------------------------------
    // currentJdkMajorVersion
    // ----------------------------------------------------------------------
    @Test
    public void testCurrentJdkMajorVersion() {
        String spec = System.getProperty("java.specification.version");
        int expected = spec.startsWith("1.") ? Integer.parseInt(spec.substring(2)) : Integer.parseInt(spec);
        assertEquals(expected, SystemUtilities.currentJdkMajorVersion());
    }

    // ----------------------------------------------------------------------
    // getCurrentProcessId
    // ----------------------------------------------------------------------
    @Test
    public void testGetCurrentProcessId() {
        String name = ManagementFactory.getRuntimeMXBean().getName(); // format: pid@host
        int at = name.indexOf('@');
        long expected = (at > 0) ? parseLongSafe(name.substring(0, at)) : 0L;
        assertEquals(expected, SystemUtilities.getCurrentProcessId());
    }

    private static long parseLongSafe(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    // ----------------------------------------------------------------------
    // createTempDirectory
    // ----------------------------------------------------------------------
    @Test
    public void testCreateTempDirectory() throws IOException {
        String prefix = "sysUtilTest_";
        File tempDir = SystemUtilities.createTempDirectory(prefix);
        try {
            assertTrue("Directory should exist", tempDir.exists() && tempDir.isDirectory());
            assertTrue("Directory name should start with prefix", tempDir.getName().startsWith(prefix));
        } finally {
            // Cleanup for the test run (deleteOnExit will also attempt deletion)
            if (tempDir.exists()) {
                tempDir.delete();
            }
        }
    }

    // ----------------------------------------------------------------------
    // getSystemTimeZone
    // ----------------------------------------------------------------------
    @Test
    public void testGetSystemTimeZone_DefaultWhenEnvMissing() {
        // We cannot reliably set/unset the TZ environment variable, so we test the fallback path.
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        assertEquals(TimeZone.getDefault().getID(), tz.getID());
    }

    // ----------------------------------------------------------------------
    // hasAvailableMemory
    // ----------------------------------------------------------------------
    @Test
    public void testHasAvailableMemory() {
        MemoryInfo info = SystemUtilities.getMemoryInfo();
        long free = info.getFreeMemory();

        // Request less than free memory -> true
        assertTrue(SystemUtilities.hasAvailableMemory(free - 1));

        // Request more than free memory -> false (unless free is Long.MAX_VALUE which it never is)
        assertFalse(SystemUtilities.hasAvailableMemory(free + 1));
    }

    // ----------------------------------------------------------------------
    // getEnvironmentVariables
    // ----------------------------------------------------------------------
    @Test
    public void testGetEnvironmentVariables_NoFilter() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertEquals(System.getenv().size(), all.size());
        assertTrue(all.keySet().containsAll(System.getenv().keySet()));
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        // Choose a key that is guaranteed to exist (pick first entry)
        String anyKey = System.getenv().keySet().iterator().next();
        Predicate<String> startsWith = k -> k.startsWith(anyKey.substring(0, Math.min(2, anyKey.length())));

        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(startsWith);
        assertNotNull(filtered);
        // All returned keys must satisfy predicate
        filtered.keySet().forEach(k -> assertTrue(startsWith.test(k)));
    }

    // ----------------------------------------------------------------------
    // getNetworkInterfaces
    // ----------------------------------------------------------------------
    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        List<NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull(list);
        // The list may be empty on very constrained environments; just verify each element is well‑formed.
        for (NetworkInfo info : list) {
            assertNotNull(info.getName());
            assertNotNull(info.getDisplayName());
            assertNotNull(info.getAddresses());
            // Addresses list may be empty but should never be null
            for (InetAddress addr : info.getAddresses()) {
                assertNotNull(addr);
            }
            // loopback flag is boolean, just ensure getter works
            assertEquals(info.isLoopback(), info.isLoopback());
        }
    }

    // ----------------------------------------------------------------------
    // addShutdownHook
    // ----------------------------------------------------------------------
    @Test
    public void testAddShutdownHook_RunsWithoutException() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SystemUtilities.addShutdownHook(() -> ran.set(true));

        // We cannot trigger JVM shutdown inside a unit test, but we can verify that adding the hook does not throw.
        assertFalse(ran.get()); // hook not executed yet
    }

    // ----------------------------------------------------------------------
    // ProcessResult simple sanity check (constructor & getters)
    // ----------------------------------------------------------------------
    @Test
    public void testProcessResultConstruction() {
        ProcessResult result = new ProcessResult(0, "out", "err");
        assertEquals(0, result.getExitCode());
        assertEquals("out", result.getOutput());
        assertEquals("err", result.getError());
    }
}
