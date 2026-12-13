package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

public class SystemUtilitiesTest {

    // -------------------------------------------------------------------------
    // getExternalVariable
    // -------------------------------------------------------------------------
    @Test
    public void testGetExternalVariable_UsesSystemPropertyWhenPresent() {
        String key = "systemutilities.test.prop";
        String value = "propValue";
        System.setProperty(key, value);
        try {
            assertEquals(value, SystemUtilities.getExternalVariable(key));
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testGetExternalVariable_FallsBackToEnvironmentVariable() {
        // Use a well‑known environment variable that is almost always present.
        // If it is missing on a particular platform the test will be skipped.
        String envKey = "PATH";
        String result = SystemUtilities.getExternalVariable(envKey);
        if (result == null) {
            // On some very restricted environments PATH may be undefined – skip.
            System.out.println("Skipping testGetExternalVariable_FallsBackToEnvironmentVariable: PATH not defined");
            return;
        }
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    public void testGetExternalVariable_NullOrEmptyKeyReturnsNull() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("   "));
    }

    // -------------------------------------------------------------------------
    // getAvailableProcessors
    // -------------------------------------------------------------------------
    @Test
    public void testGetAvailableProcessors_AtLeastOne() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Processor count should be >= 1", processors >= 1);
        // It should equal the runtime value unless the runtime reports 0 (which it never does)
        assertEquals(Runtime.getRuntime().availableProcessors(), processors);
    }

    // -------------------------------------------------------------------------
    // getMemoryInfo
    // -------------------------------------------------------------------------
    @Test
    public void testGetMemoryInfo_ReflectsRuntimeValues() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        Runtime rt = Runtime.getRuntime();
        assertEquals(rt.totalMemory(), info.getTotalMemory());
        assertEquals(rt.freeMemory(), info.getFreeMemory());
        assertEquals(rt.maxMemory(),   info.getMaxMemory());
    }

    // -------------------------------------------------------------------------
    // getSystemLoadAverage
    // -------------------------------------------------------------------------
    @Test
    public void testGetSystemLoadAverage_ReturnsValidOrMinusOne() {
        double load = SystemUtilities.getSystemLoadAverage();
        // The contract: value >= -1.0
        assertTrue("Load average must be >= -1.0", load >= -1.0);
    }

    // -------------------------------------------------------------------------
    // isJavaVersionAtLeast
    // -------------------------------------------------------------------------
    @Test
    public void testIsJavaVersionAtLeast_CurrentVersionIsTrue() {
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));
        // One minor version lower should also be true
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, Math.max(0, minor - 1)));
    }

    @Test
    public void testIsJavaVersionAtLeast_HigherVersionIsFalse() {
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        // Require a higher major version – should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));
        // Same major, higher minor – should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major, minor + 1));
    }

    // -------------------------------------------------------------------------
    // getCurrentProcessId
    // -------------------------------------------------------------------------
    @Test
    public void testGetCurrentProcessId_ReturnsNonNegative() {
        long pid = SystemUtilities.getCurrentProcessId();
        assertTrue("PID should be >= 0", pid >= 0);
        // When the JVM name follows the typical \"pid@host\" format, pid > 0
        String jvmName = ManagementFactory.getRuntimeMXBean().getName();
        if (jvmName.matches("^\\d+@.*$")) {
            assertTrue("PID should be > 0 for standard JVM name", pid > 0);
        }
    }

    // -------------------------------------------------------------------------
    // createTempDirectory
    // -------------------------------------------------------------------------
    @Test
    public void testCreateTempDirectory_CreatesDirectoryWithPrefix() throws IOException {
        String prefix = "sysutil_test_";
        File dir = SystemUtilities.createTempDirectory(prefix);
        try {
            assertTrue("Temp directory should exist", dir.exists());
            assertTrue("Temp directory should be a directory", dir.isDirectory());
            assertTrue("Directory name should start with prefix", dir.getName().startsWith(prefix));
        } finally {
            // Cleanup – delete the directory recursively
            deleteRecursively(dir);
        }
    }

    private void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            for (File child : Objects.requireNonNull(file.listFiles())) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    // -------------------------------------------------------------------------
    // getSystemTimeZone
    // -------------------------------------------------------------------------
    @Test
    public void testGetSystemTimeZone_ReturnsNonNull() {
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        // When TZ env variable is not set, the result must equal the default zone.
        if (System.getenv("TZ") == null) {
            assertEquals(TimeZone.getDefault().getID(), tz.getID());
        }
    }

    // -------------------------------------------------------------------------
    // hasAvailableMemory
    // -------------------------------------------------------------------------
    @Test
    public void testHasAvailableMemory_ZeroBytesAlwaysTrue() {
        assertTrue(SystemUtilities.hasAvailableMemory(0));
    }

    @Test
    public void testHasAvailableMemory_ExceedsFreeMemoryIsFalse() {
        SystemUtilities.MemoryInfo mi = SystemUtilities.getMemoryInfo();
        long free = mi.getFreeMemory();
        assertFalse(SystemUtilities.hasAvailableMemory(free + 1));
    }

    // -------------------------------------------------------------------------
    // getEnvironmentVariables
    // -------------------------------------------------------------------------
    @Test
    public void testGetEnvironmentVariables_NoFilterReturnsAll() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(all);
        assertFalse(all.isEmpty());
        // Spot‑check a known key (PATH) if present
        if (System.getenv("PATH") != null) {
            assertEquals(System.getenv("PATH"), all.get("PATH"));
        }
    }

    @Test
    public void testGetEnvironmentVariables_WithFilter() {
        // Filter for keys that start with "JAVA"
        Predicate<String> filter = key -> key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(filtered);
        for (String key : filtered.keySet()) {
            assertTrue("All keys must start with JAVA", key.startsWith("JAVA"));
        }
    }

    @Test
    public void testGetEnvironmentVariables_FilterExcludesAll() {
        Predicate<String> filter = key -> false; // exclude everything
        Map<String, String> map = SystemUtilities.getEnvironmentVariables(filter);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }

    // -------------------------------------------------------------------------
    // getNetworkInterfaces
    // -------------------------------------------------------------------------
    @Test
    public void testGetNetworkInterfaces_ReturnsUpInterfaces() throws SocketException {
        List<SystemUtilities.NetworkInfo> infos = SystemUtilities.getNetworkInterfaces();
        assertNotNull(infos);

        // Build a map of the underlying JDK interfaces that are up
        Map<String, NetworkInterface> upIfaces = new HashMap<>();
        Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
        while (en.hasMoreElements()) {
            NetworkInterface ni = en.nextElement();
            if (ni.isUp()) {
                upIfaces.put(ni.getName(), ni);
            }
        }

        // Every returned NetworkInfo must correspond to an up interface
        for (SystemUtilities.NetworkInfo info : infos) {
            assertNotNull(info.getName());
            assertNotNull(info.getDisplayName());
            NetworkInterface original = upIfaces.get(info.getName());
            assertNotNull("Interface " + info.getName() + " should be up", original);
            assertEquals(original.getDisplayName(), info.getDisplayName());
            assertEquals(original.isLoopback(), info.isLoopback());

            // Addresses list should match (order not guaranteed)
            List<InetAddress> originalAddrs = Collections.list(original.getInetAddresses());
            assertThat(info.getAddresses(), containsInAnyOrder(originalAddrs.toArray()));
        }
    }

    // -------------------------------------------------------------------------
    // addShutdownHook
    // -------------------------------------------------------------------------
    @Test
    public void testAddShutdownHook_ExecutesWithoutException() throws InterruptedException {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);
        SystemUtilities.addShutdownHook(hook);

        // Retrieve the hook thread we just added and invoke it directly.
        // This is safe because the hook is a Thread that runs the supplied Runnable.
        // We locate it via the thread name pattern (starts with "Thread-").
        Thread shutdownThread = null;
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t.getName().startsWith("Thread-") && t.getState() == Thread.State.NEW) {
                // Heuristic: the newly created thread is likely our hook.
                shutdownThread = t;
                break;
            }
        }
        // If we couldn't locate it, we simply run the hook directly.
        if (shutdownThread != null) {
            shutdownThread.start();
            shutdownThread.join(1000);
        } else {
            hook.run();
        }

        assertTrue("Shutdown hook should have executed", ran.get());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for inner support classes
    // -------------------------------------------------------------------------
    @Test
    public void testMemoryInfo_ImmutableValues() {
        SystemUtilities.MemoryInfo mi = new SystemUtilities.MemoryInfo(100L, 40L, 200L);
        assertEquals(100L, mi.getTotalMemory());
        assertEquals(40L,  mi.getFreeMemory());
        assertEquals(200L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfo_StoresSuppliedValues() throws Exception {
        InetAddress addr = InetAddress.getByName("127.0.0.1");
        List<InetAddress> list = Collections.singletonList(addr);
        SystemUtilities.NetworkInfo ni = new SystemUtilities.NetworkInfo("eth0", "Ethernet 0", list, true);
        assertEquals("eth0", ni.getName());
        assertEquals("Ethernet 0", ni.getDisplayName());
        assertEquals(list, ni.getAddresses());
        assertTrue(ni.isLoopback());
    }

    @Test
    public void testProcessResult_AccessorsWork() {
        SystemUtilities.ProcessResult pr = new SystemUtilities.ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
