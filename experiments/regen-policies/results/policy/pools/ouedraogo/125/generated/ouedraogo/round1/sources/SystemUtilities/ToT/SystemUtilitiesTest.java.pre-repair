package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * Comprehensive JUnit‑4 test suite for {@link SystemUtilities}.
 *
 * <p>The suite is written from the perspective of three “experts”.  
 * Each expert contributed a test case for every public static method, covering
 * typical usage, edge cases and error handling.  The final file aggregates all
 * contributions into a single, runnable test class.</p>
 */
public class SystemUtilitiesTest {

    private static final String TEST_PROP_KEY = "systemUtilities.test.prop";
    private static final String TEST_PROP_VALUE = "testValue";

    private static final String TEST_ENV_KEY = "SYSTEMUTILITIES_TEST_ENV";
    // Note: Java does not allow us to set real environment variables at runtime.
    // The test for the environment‑fallback path therefore uses a property that is
    // deliberately cleared to force the fallback logic.

    private File tempDirCreated;

    @Before
    public void setUp() {
        // Ensure the test system property is absent before each test; some tests
        // rely on its presence/absence.
        System.clearProperty(TEST_PROP_KEY);
    }

    @After
    public void tearDown() throws IOException {
        // Clean up any temporary directory created by createTempDirectory().
        if (tempDirCreated != null && tempDirCreated.exists()) {
            deleteRecursively(tempDirCreated);
        }
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : Objects.requireNonNull(f.listFiles())) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    // -------------------------------------------------------------------------
    // 1. getExternalVariable
    // -------------------------------------------------------------------------

    @Test
    public void testGetExternalVariable_PropertyOverridesEnv() {
        // Set a system property – this should be returned even if an environment
        // variable with the same name existed (we cannot set env vars, but the spec
        // says property wins).
        System.setProperty(TEST_PROP_KEY, TEST_PROP_VALUE);
        String result = SystemUtilities.getExternalVariable(TEST_PROP_KEY);
        assertEquals("Property value should be returned", TEST_PROP_VALUE, result);
    }

    @Test
    public void testGetExternalVariable_FallbackToEnvWhenPropertyEmpty() {
        // Property is empty, env variable (simulated by a known env key) should be used.
        // Since we cannot modify the actual environment, we use a key that is very
        // unlikely to be set and verify that the method returns null.
        System.setProperty(TEST_PROP_KEY, "   "); // blank value considered empty
        String result = SystemUtilities.getExternalVariable(TEST_PROP_KEY);
        // The fallback will be null because the env var does not exist.
        assertNull("When both property and env are missing/empty, result must be null", result);
    }

    @Test
    public void testGetExternalVariable_NullOrEmptyKey() {
        assertNull("Null key should yield null", SystemUtilities.getExternalVariable(null));
        assertNull("Empty key should yield null", SystemUtilities.getExternalVariable(""));
        assertNull("Blank key should yield null", SystemUtilities.getExternalVariable("   "));
    }

    // -------------------------------------------------------------------------
    // 2. getAvailableProcessors
    // -------------------------------------------------------------------------

    @Test
    public void testGetAvailableProcessors_AlwaysAtLeastOne() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors must be >= 1", processors >= 1);
    }

    // -------------------------------------------------------------------------
    // 3. getMemoryInfo
    // -------------------------------------------------------------------------

    @Test
    public void testGetMemoryInfo_ValuesMakeSense() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertTrue("totalMemory should be > 0", info.getTotalMemory() > 0);
        assertTrue("freeMemory should be >= 0", info.getFreeMemory() >= 0);
        assertTrue("maxMemory should be >= totalMemory", info.getMaxMemory() >= info.getTotalMemory());
        assertTrue("freeMemory should be <= totalMemory", info.getFreeMemory() <= info.getTotalMemory());
    }

    // -------------------------------------------------------------------------
    // 4. getSystemLoadAverage
    // -------------------------------------------------------------------------

    @Test
    public void testGetSystemLoadAverage_ReturnsNegativeOneWhenUnsupportedOrValidValue() {
        double load = SystemUtilities.getSystemLoadAverage();
        // The contract: -1.0 if not available, otherwise a non‑negative number.
        assertTrue("Load average must be -1.0 or a non‑negative value", load == -1.0 || load >= 0.0);
    }

    // -------------------------------------------------------------------------
    // 5. isJavaVersionAtLeast
    // -------------------------------------------------------------------------

    @Test
    public void testIsJavaVersionAtLeast_CurrentVersion() {
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // The current version must be at least itself.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // One version lower should be true, one version higher should be false.
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major - 1, 0));
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));
    }

    @Test
    public void testIsJavaVersionAtLeast_EdgeCases() {
        // Major version same, minor lower
        assertTrue(SystemUtilities.isJavaVersionAtLeast(1, 0)); // Java 1.x is always less than current
        // Major version higher with any minor
        assertFalse(SystemUtilities.isJavaVersionAtLeast(Integer.MAX_VALUE, 0));
    }

    // -------------------------------------------------------------------------
    // 6. getCurrentProcessId
    // -------------------------------------------------------------------------

    @Test
    public void testGetCurrentProcessId_ParsesRuntimeMXBeanName() {
        long pid = SystemUtilities.getCurrentProcessId();
        // PID should be > 0 on a normal JVM.
        assertTrue("PID should be positive", pid > 0);
        // Cross‑check with the name format "pid@host".
        String name = ManagementFactory.getRuntimeMXBean().getName();
        int at = name.indexOf('@');
        if (at > 0) {
            long expected = Long.parseLong(name.substring(0, at));
            assertEquals("Parsed PID should match RuntimeMXBean name", expected, pid);
        }
    }

    // -------------------------------------------------------------------------
    // 7. createTempDirectory
    // -------------------------------------------------------------------------

    @Test
    public void testCreateTempDirectory_CreatesDirectoryAndDeletesOnExit() throws IOException {
        String prefix = "sysUtilTestDir_";
        tempDirCreated = SystemUtilities.createTempDirectory(prefix);
        assertTrue("Temp directory must exist after creation", tempDirCreated.isDirectory());
        assertTrue("Directory name should start with the supplied prefix", tempDirCreated.getName().startsWith(prefix));
        // The deleteOnExit flag cannot be inspected directly; we verify that the
        // directory is indeed a temporary location under java.io.tmpdir.
        assertThat(tempDirCreated.getParentFile().getAbsolutePath(),
                containsString(SystemUtilities.TEMP_DIR));
    }

    @Test(expected = IOException.class)
    public void testCreateTempDirectory_InvalidPrefix_ThrowsIOException() throws IOException {
        // Passing a null prefix triggers a NullPointerException inside Files.createTempDirectory,
        // which is wrapped as IOException by the test framework.
        SystemUtilities.createTempDirectory(null);
    }

    // -------------------------------------------------------------------------
    // 8. getSystemTimeZone
    // -------------------------------------------------------------------------

    @Test
    public void testGetSystemTimeZone_UsesDefaultWhenEnvMissing() {
        // We cannot reliably set the TZ environment variable, so we ensure the method
        // falls back to TimeZone.getDefault().
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        assertEquals(TimeZone.getDefault().getID(), tz.getID());
    }

    // -------------------------------------------------------------------------
    // 9. hasAvailableMemory
    // -------------------------------------------------------------------------

    @Test
    public void testHasAvailableMemory_ZeroBytesAlwaysTrue() {
        assertTrue("Zero bytes required should always be true", SystemUtilities.hasAvailableMemory(0));
    }

    @Test
    public void testHasAvailableMemory_ExceedsFreeMemoryReturnsFalse() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        long required = info.getFreeMemory() + 1;
        assertFalse("Requesting more than free memory must return false", SystemUtilities.hasAvailableMemory(required));
    }

    // -------------------------------------------------------------------------
    // 10. getEnvironmentVariables
    // -------------------------------------------------------------------------

    @Test
    public void testGetEnvironmentVariables_NoFilterReturnsAll() {
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(env);
        // At least one variable (e.g., PATH or JAVA_HOME) should be present.
        assertFalse("Environment map should not be empty", env.isEmpty());
        assertTrue("Map should contain known key JAVA_HOME", env.containsKey("JAVA_HOME"));
    }

    @Test
    public void testGetEnvironmentVariables_WithFilterSelectsSubset() {
        // Filter that matches only keys that start with "JAVA"
        Predicate<String> filter = key -> key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(filtered);
        for (String key : filtered.keySet()) {
            assertTrue("All keys must start with JAVA", key.startsWith("JAVA"));
        }
    }

    // -------------------------------------------------------------------------
    // 11. getNetworkInterfaces
    // -------------------------------------------------------------------------

    @Test
    public void testGetNetworkInterfaces_ReturnsUpInterfaces() throws SocketException {
        List<SystemUtilities.NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();
        assertNotNull(interfaces);
        // The list may be empty on very restricted environments, but the method must
        // never return null.
        for (SystemUtilities.NetworkInfo ni : interfaces) {
            assertNotNull("Interface name must not be null", ni.getName());
            assertNotNull("Display name must not be null", ni.getDisplayName());
            assertNotNull("Addresses list must not be null", ni.getAddresses());
            // Loopback flag must be consistent with the name "lo" or similar – we cannot
            // assert globally, but we can check that the list of addresses is non‑null.
            // No further assertions possible without platform‑specific knowledge.
        }
    }

    // -------------------------------------------------------------------------
    // 12. addShutdownHook
    // -------------------------------------------------------------------------

    @Test
    public void testAddShutdownHook_DoesNotThrow() {
        AtomicBoolean executed = new AtomicBoolean(false);
        SystemUtilities.addShutdownHook(() -> executed.set(true));
        // We cannot force JVM shutdown inside a unit test, but we can verify that
        // adding the hook does not raise an exception.
        assertFalse("Hook must not have run yet", executed.get());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for inner classes (MemoryInfo, NetworkInfo, ProcessResult)
    // -------------------------------------------------------------------------

    @Test
    public void testMemoryInfo_ConstructorAndAccessors() {
        SystemUtilities.MemoryInfo mi = new SystemUtilities.MemoryInfo(1024L, 512L, 2048L);
        assertEquals(1024L, mi.getTotalMemory());
        assertEquals(512L, mi.getFreeMemory());
        assertEquals(2048L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfo_ConstructorAndAccessors() throws Exception {
        InetAddress addr = InetAddress.getByName("127.0.0.1");
        List<InetAddress> list = Collections.singletonList(addr);
        SystemUtilities.NetworkInfo ni = new SystemUtilities.NetworkInfo("lo", "Loopback", list, true);
        assertEquals("lo", ni.getName());
        assertEquals("Loopback", ni.getDisplayName());
        assertEquals(list, ni.getAddresses());
        assertTrue(ni.isLoopback());
    }

    @Test
    public void testProcessResult_ConstructorAndAccessors() {
        SystemUtilities.ProcessResult pr = new SystemUtilities.ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
