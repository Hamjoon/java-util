package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemUtilitiesTest {

    // -----------------------------------------------------------------------
    // Helper methods for manipulating environment variables (reflection hack)
    // -----------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> clazz = env.getClass();
        Field m = null;
        // For the process environment map on most JDKs
        try {
            m = clazz.getDeclaredField("m");
        } catch (NoSuchFieldException e) {
            // For the case of the unmodifiable map wrapper
            Class<?>[] classes = Collections.class.getDeclaredClasses();
            for (Class<?> cl : classes) {
                if ("java.util.Collections$UnmodifiableMap".equals(cl.getName())) {
                    Field f = cl.getDeclaredField("m");
                    f.setAccessible(true);
                    m = f;
                    break;
                }
            }
        }
        if (m == null) {
            throw new IllegalStateException("Unable to locate the environment map field");
        }
        m.setAccessible(true);
        Map<String, String> mutableEnv = (Map<String, String>) m.get(env);
        if (value == null) {
            mutableEnv.remove(key);
        } else {
            mutableEnv.put(key, value);
        }
    }

    private String originalTmpDir;

    @Before
    public void saveOriginalTmpDir() {
        originalTmpDir = System.getProperty("java.io.tmpdir");
    }

    @After
    public void restoreOriginalTmpDir() {
        System.setProperty("java.io.tmpdir", originalTmpDir);
    }

    // -----------------------------------------------------------------------
    // Tests for getExternalVariable
    // -----------------------------------------------------------------------
    @Test
    public void testGetExternalVariable_NullOrEmpty() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    @Test
    public void testGetExternalVariable_PropertyTakesPrecedence() throws Exception {
        String key = "SYSTEM_UTILITIES_TEST_PROP";
        System.setProperty(key, "propValue");
        try {
            // Ensure there is also an env var with a different value (should be ignored)
            setEnv(key, "envValue");
            String result = SystemUtilities.getExternalVariable(key);
            assertEquals("propValue", result);
        } finally {
            System.clearProperty(key);
            setEnv(key, null);
        }
    }

    @Test
    public void testGetExternalVariable_EnvFallback() throws Exception {
        String key = "SYSTEM_UTILITIES_TEST_ENV";
        System.clearProperty(key);
        setEnv(key, "envOnlyValue");
        try {
            String result = SystemUtilities.getExternalVariable(key);
            assertEquals("envOnlyValue", result);
        } finally {
            setEnv(key, null);
        }
    }

    @Test
    public void testGetExternalVariable_NotFound() {
        String result = SystemUtilities.getExternalVariable("NON_EXISTENT_VAR_12345");
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // Tests for getAvailableProcessors
    // -----------------------------------------------------------------------
    @Test
    public void testGetAvailableProcessors_AtLeastOne() {
        int cpus = SystemUtilities.getAvailableProcessors();
        assertTrue("Processor count should be >= 1", cpus >= 1);
    }

    // -----------------------------------------------------------------------
    // Tests for getMemoryInfo
    // -----------------------------------------------------------------------
    @Test
    public void testGetMemoryInfo_ValuesAreConsistent() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertThat(info.getTotalMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getFreeMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getMaxMemory(), greaterThanOrEqualTo(0L));
        // total >= free
        assertTrue(info.getTotalMemory() >= info.getFreeMemory());
    }

    // -----------------------------------------------------------------------
    // Tests for getSystemLoadAverage
    // -----------------------------------------------------------------------
    @Test
    public void testGetSystemLoadAverage_ReturnsValidOrMinusOne() {
        double load = SystemUtilities.getSystemLoadAverage();
        assertTrue("Load should be >= -1.0", load >= -1.0);
    }

    // -----------------------------------------------------------------------
    // Tests for isJavaVersionAtLeast
    // -----------------------------------------------------------------------
    @Test
    public void testIsJavaVersionAtLeast_CurrentVersion() {
        // Parse current version from the static constant
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // Should be true for the exact version
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // Should be false for a higher major version
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 10, 0));
    }

    // -----------------------------------------------------------------------
    // Tests for currentJdkMajorVersion
    // -----------------------------------------------------------------------
    @Test
    public void testCurrentJdkMajorVersion_MatchesSystemProperty() {
        int expected;
        String spec = System.getProperty("java.specification.version");
        if (spec.startsWith("1.")) {
            expected = Integer.parseInt(spec.substring(2));
        } else {
            expected = Integer.parseInt(spec);
        }
        assertEquals(expected, SystemUtilities.currentJdkMajorVersion());
    }

    // -----------------------------------------------------------------------
    // Tests for getCurrentProcessId
    // -----------------------------------------------------------------------
    @Test
    public void testGetCurrentProcessId_ParsesRuntimeName() {
        long pid = SystemUtilities.getCurrentProcessId();
        // PID should be non‑negative; 0 indicates parsing failure
        assertTrue(pid >= 0);
        // Cross‑check with the name format "pid@hostname"
        String name = ManagementFactory.getRuntimeMXBean().getName();
        int at = name.indexOf('@');
        if (at > 0) {
            try {
                long expected = Long.parseLong(name.substring(0, at));
                assertEquals(expected, pid);
            } catch (NumberFormatException ignored) {
                // If the format is unexpected we accept pid == 0
                assertEquals(0, pid);
            }
        } else {
            assertEquals(0, pid);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for createTempDirectory
    // -----------------------------------------------------------------------
    @Test
    public void testCreateTempDirectory_CreatesAndDeletesOnExit() throws IOException {
        String prefix = "sysUtilTestDir_";
        File dir = SystemUtilities.createTempDirectory(prefix);
        assertTrue("Temp directory should exist", dir.exists());
        assertTrue("Temp directory should be a directory", dir.isDirectory());
        assertTrue("Directory name should start with prefix", dir.getName().startsWith(prefix));
        // The directory will be scheduled for deletion on JVM exit; we delete it now to keep the test clean
        assertTrue("Should be able to delete the temporary directory", dir.delete());
    }

    // -----------------------------------------------------------------------
    // Tests for getSystemTimeZone
    // -----------------------------------------------------------------------
    @Test
    public void testGetSystemTimeZone_UsesEnvWhenPresent() throws Exception {
        String originalTz = System.getenv("TZ");
        try {
            setEnv("TZ", "GMT");
            TimeZone tz = SystemUtilities.getSystemTimeZone();
            assertEquals("GMT", tz.getID());
        } finally {
            // Restore original environment
            if (originalTz != null) {
                setEnv("TZ", originalTz);
            } else {
                setEnv("TZ", null);
            }
        }
    }

    @Test
    public void testGetSystemTimeZone_InvalidEnvFallsBackToDefault() throws Exception {
        String originalTz = System.getenv("TZ");
        try {
            setEnv("TZ", "INVALID/ZONE");
            TimeZone tz = SystemUtilities.getSystemTimeZone();
            // TimeZone.getTimeZone returns GMT for unknown IDs, but the method catches the exception and falls back
            assertEquals(TimeZone.getDefault().getID(), tz.getID());
        } finally {
            if (originalTz != null) {
                setEnv("TZ", originalTz);
            } else {
                setEnv("TZ", null);
            }
        }
    }

    // -----------------------------------------------------------------------
    // Tests for hasAvailableMemory
    // -----------------------------------------------------------------------
    @Test
    public void testHasAvailableMemory_ZeroBytesAlwaysTrue() {
        assertTrue(SystemUtilities.hasAvailableMemory(0));
    }

    @Test
    public void testHasAvailableMemory_LargeNumberMayBeFalse() {
        // Request a huge amount of memory that is unlikely to be free
        long huge = Long.MAX_VALUE / 2;
        boolean result = SystemUtilities.hasAvailableMemory(huge);
        // Result can be true on a machine with massive memory; we only assert that the method does not throw
        assertNotNull(result);
    }

    // -----------------------------------------------------------------------
    // Tests for getEnvironmentVariables
    // -----------------------------------------------------------------------
    @Test
    public void testGetEnvironmentVariables_NoFilterReturnsAll() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(all);
        assertEquals(System.getenv().size(), all.size());
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        Predicate<String> filter = key -> key.startsWith("PATH") || key.startsWith("HOME");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(filtered);
        // Every key must satisfy the predicate
        for (String key : filtered.keySet()) {
            assertTrue(key.startsWith("PATH") || key.startsWith("HOME"));
        }
    }

    // -----------------------------------------------------------------------
    // Tests for getNetworkInterfaces
    // -----------------------------------------------------------------------
    @Test
    public void testGetNetworkInterfaces_ReturnsNonNullList() throws SocketException {
        List<SystemUtilities.NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull(list);
        // The list may be empty on very constrained environments, but the method must not fail
        for (SystemUtilities.NetworkInfo info : list) {
            assertNotNull(info.getName());
            assertNotNull(info.getDisplayName());
            assertNotNull(info.getAddresses());
            // Addresses may be empty, but the list itself must be non‑null
            for (InetAddress addr : info.getAddresses()) {
                assertNotNull(addr);
            }
        }
    }

    // -----------------------------------------------------------------------
    // Tests for addShutdownHook (basic sanity)
    // -----------------------------------------------------------------------
    @Test
    public void testAddShutdownHook_DoesNotThrow() {
        // Hook that flips a flag; we cannot trigger JVM shutdown, but we can verify that adding the hook succeeds.
        final boolean[] ran = {false};
        SystemUtilities.addShutdownHook(() -> ran[0] = true);
        // No exception means success; we also ensure the hook is not executed yet.
        assertFalse(ran[0]);
    }

    // -----------------------------------------------------------------------
    // Tests for inner value objects (MemoryInfo, NetworkInfo, ProcessResult)
    // -----------------------------------------------------------------------
    @Test
    public void testMemoryInfo_Getters() {
        SystemUtilities.MemoryInfo mi = new SystemUtilities.MemoryInfo(100L, 50L, 200L);
        assertEquals(100L, mi.getTotalMemory());
        assertEquals(50L, mi.getFreeMemory());
        assertEquals(200L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfo_Getters() throws Exception {
        InetAddress addr = InetAddress.getByName("127.0.0.1");
        SystemUtilities.NetworkInfo ni = new SystemUtilities.NetworkInfo(
                "lo0", "Loopback Interface", Collections.singletonList(addr), true);
        assertEquals("lo0", ni.getName());
        assertEquals("Loopback Interface", ni.getDisplayName());
        assertEquals(1, ni.getAddresses().size());
        assertEquals(addr, ni.getAddresses().get(0));
        assertTrue(ni.isLoopback());
    }

    @Test
    public void testProcessResult_Getters() {
        SystemUtilities.ProcessResult pr = new SystemUtilities.ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
