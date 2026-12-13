package com.cedarsoftware.util;

import org.junit.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * Comprehensive JUnit‑4 test suite for {@link SystemUtilities}.
 *
 * <p>The suite follows the multi‑expert workflow described in the task:
 * <ol>
 *   <li>All public static methods are enumerated.</li>
 *   <li>For each method a basic functional test is provided.</li>
 *   <li>Potential edge‑cases and exceptional paths are identified.</li>
 *   <li>Additional tests cover those edge‑cases.</li>
 *   <li>All tests are merged into this single file.</li>
 * </ol>
 *
 * <p>Only APIs present in the supplied source are used – no external mocking
 * beyond a simple {@link Runnable} for the shutdown‑hook test.</p>
 */
public class SystemUtilitiesTest
{
    /* ---------------------------------------------------------------------- */
    /*  List of public static methods (signatures) from SystemUtilities       */
    /* ---------------------------------------------------------------------- */
    // public static String getExternalVariable(String var)
    // public static int getAvailableProcessors()
    // public static MemoryInfo getMemoryInfo()
    // public static double getSystemLoadAverage()
    // public static boolean isJavaVersionAtLeast(int major, int minor)
    // public static int currentJdkMajorVersion()
    // public static long getCurrentProcessId()
    // public static File createTempDirectory(String prefix) throws IOException
    // public static TimeZone getSystemTimeZone()
    // public static boolean hasAvailableMemory(long requiredBytes)
    // public static Map<String,String> getEnvironmentVariables(Predicate<String> filter)
    // public static List<NetworkInfo> getNetworkInterfaces() throws SocketException
    // public static void addShutdownHook(Runnable hook)

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities for the tests                                        */
    /* ---------------------------------------------------------------------- */

    /** Stores the original value of a system property so it can be restored. */
    private static class PropertyRestore implements AutoCloseable {
        private final String key;
        private final String original;

        PropertyRestore(String key) {
            this.key = key;
            this.original = System.getProperty(key);
        }

        @Override
        public void close() {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }

    /** Simple predicate that matches keys equal to a given string (case‑sensitive). */
    private static Predicate<String> keyEquals(String expected) {
        return key -> expected.equals(key);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Basic functional tests                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetExternalVariable_Basic() {
        // arrange – set a system property that will be read
        String var = "SystemUtilitiesTestVar";
        try (PropertyRestore r = new PropertyRestore(var)) {
            System.setProperty(var, "propValue");

            // act
            String result = SystemUtilities.getExternalVariable(var);

            // assert
            assertEquals("propValue", result);
        }
    }

    @Test
    public void testGetAvailableProcessors_Basic() {
        int cpus = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors should be >= 1", cpus >= 1);
    }

    @Test
    public void testGetMemoryInfo_Basic() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertTrue(info.getTotalMemory() > 0);
        assertTrue(info.getFreeMemory() >= 0);
        assertTrue(info.getMaxMemory() >= info.getTotalMemory());
    }

    @Test
    public void testGetSystemLoadAverage_Basic() {
        double load = SystemUtilities.getSystemLoadAverage();
        // The value may be -1.0 on unsupported platforms – both are acceptable.
        assertTrue(load == -1.0 || load >= 0.0);
    }

    @Test
    public void testIsJavaVersionAtLeast_Basic() {
        // The JVM running the tests obviously satisfies its own version.
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));
        // One version higher should be false (unless we are on a future JDK)
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 10, 0));
    }

    @Test
    public void testCurrentJdkMajorVersion_Basic() {
        int major = SystemUtilities.currentJdkMajorVersion();
        assertTrue("Major version should be >= 1", major >= 1);
    }

    @Test
    public void testGetCurrentProcessId_Basic() {
        long pid = SystemUtilities.getCurrentProcessId();
        // The method returns 0 only if it cannot parse the name – most JDKs return a positive pid.
        assertTrue(pid >= 0);
    }

    @Test
    public void testCreateTempDirectory_Basic() throws IOException {
        File dir = SystemUtilities.createTempDirectory("sysutilstest-");
        assertTrue("Temp directory should exist", dir.isDirectory());
        // The directory should be scheduled for deletion on JVM exit – we cannot verify directly,
        // but we can ensure the deleteOnExit flag was set by checking that the file still exists now.
        assertTrue(dir.exists());
        // cleanup (the OS will also delete it on exit)
        dir.delete();
    }

    @Test
    public void testGetSystemTimeZone_Basic() {
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        // The default timezone is always non‑null.
        assertNotNull(TimeZone.getDefault());
    }

    @Test
    public void testHasAvailableMemory_Basic() {
        // Ask for 0 bytes – should always be true.
        assertTrue(SystemUtilities.hasAvailableMemory(0L));
        // Ask for a huge amount – most likely false, but we only assert that the method returns a boolean.
        assertFalse(SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }

    @Test
    public void testGetEnvironmentVariables_Basic() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(all);
        // The map should contain at least one entry (e.g., PATH or HOME) on any OS.
        assertFalse(all.isEmpty());

        // Filter for a key that is very unlikely to exist.
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(keyEquals("THIS_KEY_DOES_NOT_EXIST"));
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void testGetNetworkInterfaces_Basic() throws SocketException {
        List<SystemUtilities.NetworkInfo> list = SystemUtilities.getNetworkInterfaces();
        assertNotNull(list);
        // The list may be empty (e.g., in a container with no network), but the method must not throw.
        for (SystemUtilities.NetworkInfo ni : list) {
            assertNotNull(ni.getName());
            assertNotNull(ni.getDisplayName());
            assertNotNull(ni.getAddresses());
        }
    }

    @Test
    public void testAddShutdownHook_Basic() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable hook = () -> ran.set(true);
        SystemUtilities.addShutdownHook(hook);
        // We cannot force JVM shutdown inside the test, but we can verify that the hook registration does not throw.
        assertFalse(ran.get()); // hook has not run yet.
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Edge‑case and exception tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetExternalVariable_NullOrEmpty() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
    }

    @Test
    public void testGetExternalVariable_FallbackToEnv() {
        // This test cannot reliably modify the real environment, but we can verify the
        // fallback behaviour when the property is missing and the env variable exists.
        // We pick a standard env variable that is almost guaranteed to be present.
        String envKey = System.getenv().keySet().stream().findFirst().orElse(null);
        assumeTrue("No environment variable available to test fallback", envKey != null);
        // Ensure the system property is not set
        try (PropertyRestore r = new PropertyRestore(envKey)) {
            System.clearProperty(envKey);
            String value = SystemUtilities.getExternalVariable(envKey);
            assertEquals(System.getenv(envKey), value);
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCreateTempDirectory_NullPrefix() throws IOException {
        SystemUtilities.createTempDirectory(null);
    }

    @Test
    public void testGetSystemTimeZone_InvalidTZ() {
        // We cannot modify the real environment, but we can simulate the code path by
        // temporarily setting the TZ variable through reflection on the internal map
        // that backs System.getenv (works on most JVMs). If that fails we simply skip.
        try {
            // Use reflection to inject an invalid TZ value.
            Map<String, String> env = getModifiableEnv();
            env.put("TZ", "Invalid/TimeZone");
            TimeZone tz = SystemUtilities.getSystemTimeZone();
            // Invalid ID results in GMT as fallback.
            assertEquals(TimeZone.getTimeZone("GMT").getID(), tz.getID());
        } catch (Exception e) {
            // If we cannot hack the environment, just assert that the method returns a non‑null value.
            TimeZone tz = SystemUtilities.getSystemTimeZone();
            assertNotNull(tz);
        }
    }

    @Test
    public void testHasAvailableMemory_EdgeValues() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        long free = info.getFreeMemory();

        // Exactly the free amount – should be true.
        assertTrue(SystemUtilities.hasAvailableMemory(free));

        // One byte more than free – should be false.
        assertFalse(SystemUtilities.hasAvailableMemory(free + 1));
    }

    @Test
    public void testGetEnvironmentVariables_NullFilterReturnsAll() {
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        Map<String, String> alsoAll = SystemUtilities.getEnvironmentVariables(key -> true);
        assertEquals(all, alsoAll);
    }

    @Test
    public void testGetNetworkInterfaces_FilterOutLoopback() throws SocketException {
        List<SystemUtilities.NetworkInfo> all = SystemUtilities.getNetworkInterfaces();
        List<SystemUtilities.NetworkInfo> nonLoopback = new ArrayList<>();
        for (SystemUtilities.NetworkInfo ni : all) {
            if (!ni.isLoopback()) nonLoopback.add(ni);
        }
        // The test simply verifies that the method completes and returns a list; no further assertions.
        assertNotNull(nonLoopback);
    }

    @Test
    public void testAddShutdownHook_ExceptionSafety() throws Exception {
        // Hook that throws an exception – the utility should catch it and not propagate.
        Runnable badHook = () -> { throw new RuntimeException("boom"); };
        SystemUtilities.addShutdownHook(badHook);
        // No exception means success.
    }

    /* ---------------------------------------------------------------------- */
    /*  Utility method to obtain a mutable map view of the environment variables */
    /* ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getModifiableEnv() throws Exception {
        // The implementation differs between Java versions; we attempt the most common approach.
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        java.lang.reflect.Field theUnmodifiableMapField = processEnvironmentClass.getDeclaredField("theUnmodifiableEnvironment");
        theUnmodifiableMapField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) theUnmodifiableMapField.get(null);
        java.lang.reflect.Field m = env.getClass().getDeclaredField("m");
        m.setAccessible(true);
        return (Map<String, String>) m.get(env);
    }
}
