package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import com.cedarsoftware.util.SystemUtilities.ProcessResult;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.SocketException;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemUtilitiesTest {

    // -------------------------------------------------------------------------
    // Helper fields for restoring system state after tests
    // -------------------------------------------------------------------------
    private String originalUserHome;
    private String originalTmpDir;
    private String originalOsName;
    private String originalJavaVersion;

    @Before
    public void saveSystemProperties() {
        originalUserHome = System.getProperty("user.home");
        originalTmpDir = System.getProperty("java.io.tmpdir");
        originalOsName = System.getProperty("os.name");
        originalJavaVersion = System.getProperty("java.version");
    }

    @After
    public void restoreSystemProperties() {
        if (originalUserHome != null) System.setProperty("user.home", originalUserHome);
        if (originalTmpDir != null) System.setProperty("java.io.tmpdir", originalTmpDir);
        if (originalOsName != null) System.setProperty("os.name", originalOsName);
        if (originalJavaVersion != null) System.setProperty("java.version", originalJavaVersion);
    }

    // -------------------------------------------------------------------------
    // 1. getExternalVariable
    // -------------------------------------------------------------------------
    @Test
    public void testGetExternalVariable_NullOrEmpty() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    @Test
    public void testGetExternalVariable_FromSystemProperty() {
        String key = "SystemUtilitiesTestProp";
        String value = "propValue";
        System.setProperty(key, value);
        try {
            assertEquals(value, SystemUtilities.getExternalVariable(key));
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testGetExternalVariable_FallbackToEnvWhenPropertyMissing() {
        // We cannot reliably set an environment variable at runtime, so we only verify
        // that when the property is missing the method returns null (most CI envs do not
        // have a variable with this random name).
        String key = "UNLIKELY_ENV_VAR_12345";
        System.clearProperty(key);
        assertNull(SystemUtilities.getExternalVariable(key));
    }

    // -------------------------------------------------------------------------
    // 2. getAvailableProcessors
    // -------------------------------------------------------------------------
    @Test
    public void testGetAvailableProcessors_AtLeastOne() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors should be >= 1", processors >= 1);
    }

    // -------------------------------------------------------------------------
    // 3. getMemoryInfo
    // -------------------------------------------------------------------------
    @Test
    public void testGetMemoryInfo_BasicProperties() {
        MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertTrue(info.getTotalMemory() > 0);
        assertTrue(info.getFreeMemory() >= 0);
        assertTrue(info.getMaxMemory() > 0);
        // free memory should never exceed total memory
        assertThat(info.getFreeMemory(), lessThanOrEqualTo(info.getTotalMemory()));
    }

    // -------------------------------------------------------------------------
    // 4. getSystemLoadAverage
    // -------------------------------------------------------------------------
    @Test
    public void testGetSystemLoadAverage_ReturnsNonNegativeOrMinusOne() {
        double load = SystemUtilities.getSystemLoadAverage();
        // The spec says -1.0 is returned when not available.
        assertTrue("Load average must be >= -1.0", load >= -1.0);
    }

    // -------------------------------------------------------------------------
    // 5. isJavaVersionAtLeast
    // -------------------------------------------------------------------------
    @Test
    public void testIsJavaVersionAtLeast_CurrentVersion() {
        // Determine current version from the static field
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // The current version must be at least itself
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // One minor version lower must also be true
        if (minor > 0) {
            assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor - 1));
        } else if (major > 1) {
            assertTrue(SystemUtilities.isJavaVersionAtLeast(major - 1, 99));
        }

        // A version higher than current must be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));
    }

    // -------------------------------------------------------------------------
    // 6. getCurrentProcessId
    // -------------------------------------------------------------------------
    @Test
    public void testGetCurrentProcessId_ValidPid() {
        long pid = SystemUtilities.getCurrentProcessId();
        assertTrue("PID should be non‑negative", pid >= 0);
        // Most JVMs report a positive pid
        assertTrue("PID should be > 0 on typical JVMs", pid > 0);
    }

    // -------------------------------------------------------------------------
    // 7. createTempDirectory
    // -------------------------------------------------------------------------
    @Test
    public void testCreateTempDirectory_NormalPrefix() throws IOException {
        File dir = SystemUtilities.createTempDirectory("sysUtilTest");
        try {
            assertTrue("Temp directory should exist", dir.exists() && dir.isDirectory());
            // Verify that the directory will be deleted on exit (the flag is set internally;
            // we cannot force JVM exit here, but we can check the method does not throw)
        } finally {
            // Clean up manually to avoid littering the file system during test runs
            if (dir.exists()) {
                assertTrue(dir.delete());
            }
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCreateTempDirectory_NullPrefix_Throws() throws IOException {
        SystemUtilities.createTempDirectory(null);
    }

    // -------------------------------------------------------------------------
    // 8. getSystemTimeZone
    // -------------------------------------------------------------------------
    @Test
    public void testGetSystemTimeZone_DefaultWhenNoTZEnv() {
        // Ensure TZ env var is not set for the test (cannot guarantee, but we can still
        // check that the method never returns null)
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull("Timezone must never be null", tz);
    }

    // -------------------------------------------------------------------------
    // 9. hasAvailableMemory
    // -------------------------------------------------------------------------
    @Test
    public void testHasAvailableMemory_ZeroBytesAlwaysTrue() {
        assertTrue(SystemUtilities.hasAvailableMemory(0));
    }

    @Test
    public void testHasAvailableMemory_UnreasonableAmountFalse() {
        // Request a huge amount (larger than max memory) – should be false
        long huge = Runtime.getRuntime().maxMemory() + 1;
        assertFalse(SystemUtilities.hasAvailableMemory(huge));
    }

    // -------------------------------------------------------------------------
    // 10. getEnvironmentVariables
    // -------------------------------------------------------------------------
    @Test
    public void testGetEnvironmentVariables_NoFilterReturnsAll() {
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(env);
        assertEquals(System.getenv().size(), env.size());
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        Predicate<String> filter = key -> key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(filtered);
        // Every key must satisfy the predicate
        for (String key : filtered.keySet()) {
            assertTrue(key.startsWith("JAVA"));
        }
    }

    // -------------------------------------------------------------------------
    // 11. getNetworkInterfaces
    // -------------------------------------------------------------------------
    @Test
    public void testGetNetworkInterfaces_BasicExecution() throws SocketException {
        List<NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull(list);
        // The list may be empty on machines without network interfaces, but should never be null
        for (NetworkInfo ni : list) {
            assertNotNull(ni.getName());
            assertNotNull(ni.getDisplayName());
            assertNotNull(ni.getAddresses());
        }
    }

    // -------------------------------------------------------------------------
    // 12. addShutdownHook
    // -------------------------------------------------------------------------
    @Test
    public void testAddShutdownHook_DoesNotThrow() {
        // Use a flag that will be set when the hook runs.
        final boolean[] ran = {false};
        Runnable hook = () -> ran[0] = true;

        // Adding the hook should not throw.
        SystemUtilities.addShutdownHook(hook);

        // We cannot trigger JVM shutdown in a unit test, but we can verify that the
        // hook runnable is not null and that the method completed.
        assertFalse("Hook should not have run yet", ran[0]);
    }

    // -------------------------------------------------------------------------
    // 13. Support classes: MemoryInfo, NetworkInfo, ProcessResult
    // -------------------------------------------------------------------------
    @Test
    public void testMemoryInfo_ConstructorAndGetters() {
        MemoryInfo mi = new MemoryInfo(1024L, 512L, 2048L);
        assertEquals(1024L, mi.getTotalMemory());
        assertEquals(512L, mi.getFreeMemory());
        assertEquals(2048L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfo_ConstructorAndGetters() {
        List<java.net.InetAddress> addrs = java.util.Collections.emptyList();
        NetworkInfo ni = new NetworkInfo("eth0", "Ethernet 0", addrs, false);
        assertEquals("eth0", ni.getName());
        assertEquals("Ethernet 0", ni.getDisplayName());
        assertEquals(addrs, ni.getAddresses());
        assertFalse(ni.isLoopback());
    }

    @Test
    public void testProcessResult_ConstructorAndGetters() {
        ProcessResult pr = new ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
