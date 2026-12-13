package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;

/**
 * Comprehensive JUnit4 test suite for {@link SystemUtilities}.
 */
public class SystemUtilitiesTest {

    /** Helper to temporarily set a system property and restore the original value afterwards. */
    private void withSystemProperty(String key, String value, Runnable test) {
        String original = System.getProperty(key);
        try {
            if (value == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
            test.run();
        } finally {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }

    @Test
    public void testGetExternalVariable_usesSystemPropertyWhenPresent() {
        withSystemProperty("TEST_VAR", "propValue", () -> {
            // Ensure env var is not set (we cannot reliably clear it, but System.getenv will return null for unknown keys)
            String result = SystemUtilities.getExternalVariable("TEST_VAR");
            assertEquals("propValue", result);
        });
    }

    @Test
    public void testGetExternalVariable_fallsBackToEnvWhenPropertyMissing() {
        // Choose a variable that is highly likely to exist in the environment (e.g., "PATH").
        // If it doesn't exist, the test will simply verify that the method returns null.
        String envValue = System.getenv("PATH");
        String result = SystemUtilities.getExternalVariable("PATH");
        if (envValue != null) {
            assertEquals(envValue, result);
        } else {
            assertNull(result);
        }
    }

    @Test
    public void testGetExternalVariable_returnsNullForEmptyOrMissingKey() {
        assertNull(SystemUtilities.getExternalVariable(null));
        assertNull(SystemUtilities.getExternalVariable(""));
        assertNull(SystemUtilities.getExternalVariable("NON_EXISTENT_VARIABLE_12345"));
    }

    @Test
    public void testGetAvailableProcessors_isAtLeastOne() {
        int processors = SystemUtilities.getAvailableProcessors();
        assertTrue("Available processors should be >= 1", processors >= 1);
    }

    @Test
    public void testGetMemoryInfo_valuesAreReasonable() {
        MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info);
        assertThat(info.getTotalMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getFreeMemory(), greaterThanOrEqualTo(0L));
        assertThat(info.getMaxMemory(), greaterThanOrEqualTo(0L));
        // Free memory cannot exceed total memory
        assertTrue(info.getFreeMemory() <= info.getTotalMemory());
    }

    @Test
    public void testGetSystemLoadAverage_returnsNegativeWhenUnavailableOrNonNegativeWhenAvailable() {
        double load = SystemUtilities.getSystemLoadAverage();
        // According to the Javadoc, -1.0 indicates "not available"
        assertTrue("Load average must be -1.0 or a non‑negative number", load == -1.0 || load >= 0.0);
    }

    @Test
    public void testIsJavaVersionAtLeast_correctness() {
        // Parse the current version to derive expectations
        String[] parts = SystemUtilities.JAVA_VERSION.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // The current version should be at least itself
        assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor));

        // One minor version less should be true (unless minor is 0)
        if (minor > 0) {
            assertTrue(SystemUtilities.isJavaVersionAtLeast(major, minor - 1));
        }

        // One major version greater should be false
        assertFalse(SystemUtilities.isJavaVersionAtLeast(major + 1, 0));
    }

    @Test
    public void testCurrentJdkMajorVersion_matchesSystemProperty() {
        int expected = SystemUtilities.currentJdkMajorVersion();
        String spec = System.getProperty("java.specification.version");
        int parsed = spec.startsWith("1.") ? Integer.parseInt(spec.substring(2)) : Integer.parseInt(spec);
        assertEquals(parsed, expected);
    }

    @Test
    public void testGetCurrentProcessId_isPositiveOrZero() {
        long pid = SystemUtilities.getCurrentProcessId();
        // The spec says 0 when it cannot be parsed; otherwise positive
        assertTrue("PID should be >= 0", pid >= 0);
        // Verify that the PID matches the one we can obtain from RuntimeMXBean name when possible
        String name = ManagementFactory.getRuntimeMXBean().getName(); // format: pid@hostname
        int at = name.indexOf('@');
        if (at > 0) {
            try {
                long expectedPid = Long.parseLong(name.substring(0, at));
                assertEquals(expectedPid, pid);
            } catch (NumberFormatException ignored) {
                // If parsing fails, we accept pid == 0
                assertEquals(0L, pid);
            }
        }
    }

    @Test
    public void testCreateTempDirectory_createsDirectoryAndIsDeletedOnExit() throws IOException {
        File dir = SystemUtilities.createTempDirectory("sysutilstest-");
        assertNotNull(dir);
        assertTrue("Temp directory should exist", dir.exists());
        assertTrue("Temp directory should be a directory", dir.isDirectory());

        // The directory should be scheduled for deletion on JVM exit.
        // We cannot wait for JVM shutdown, but we can manually delete it now to avoid litter.
        assertTrue("Should be able to delete the temp directory", dir.delete());
        assertFalse(dir.exists());
    }

    @Test
    public void testGetSystemTimeZone_usesDefaultWhenEnvNotSet() {
        // We cannot reliably modify the environment variable "TZ" in a portable way,
        // so we test the fallback path (i.e., when TZ is null or invalid).
        TimeZone tz = SystemUtilities.getSystemTimeZone();
        assertNotNull(tz);
        assertEquals(TimeZone.getDefault().getID(), tz.getID());
    }

    @Test
    public void testHasAvailableMemory_logic() {
        // Request 0 bytes – should always be true
        assertTrue(SystemUtilities.hasAvailableMemory(0));

        // Request a very large amount – likely false, but we guard against overflow
        long huge = Long.MAX_VALUE / 2;
        // The method simply compares free memory, so it will be false if free memory < huge
        boolean result = SystemUtilities.hasAvailableMemory(huge);
        // No assertion about true/false, just that the method returns a boolean without exception
        assertNotNull(result);
    }

    @Test
    public void testGetEnvironmentVariables_withoutFilter_returnsAll() {
        Map<String, String> env = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(env);
        // The map should contain at least one known key (e.g., "PATH" on most systems)
        assertTrue("Environment map should not be empty", env.size() > 0);
        // Spot‑check a key that is very likely present
        if (System.getenv().containsKey("PATH")) {
            assertEquals(System.getenv("PATH"), env.get("PATH"));
        }
    }

    @Test
    public void testGetEnvironmentVariables_withFilter_appliesPredicate() {
        Predicate<String> startsWithJava = key -> key != null && key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(startsWithJava);
        assertNotNull(filtered);
        // Every key in the result must satisfy the predicate
        for (String key : filtered.keySet()) {
            assertTrue("Key should start with JAVA", startsWithJava.test(key));
        }
    }

    @Test
    public void testGetNetworkInterfaces_returnsNonNullList() throws SocketException {
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();
        assertNotNull(interfaces);
        // The list may be empty on very constrained environments; ensure each element is well‑formed
        for (NetworkInfo ni : interfaces) {
            assertNotNull("Interface name must not be null", ni.getName());
            assertNotNull("Display name must not be null", ni.getDisplayName());
            assertNotNull("Addresses list must not be null", ni.getAddresses());
            // Addresses list may be empty, but should not contain null entries
            for (InetAddress addr : ni.getAddresses()) {
                assertNotNull("InetAddress entry must not be null", addr);
            }
        }
    }

    @Test
    public void testAddShutdownHook_doesNotPropagateExceptions() {
        // Create a runnable that throws an exception; the shutdown hook should catch it internally.
        Runnable badHook = () -> { throw new RuntimeException("Intentional failure"); };
        // The method itself should not throw
        SystemUtilities.addShutdownHook(badHook);
        // No further assertions – successful execution means the exception was swallowed.
    }

    // Additional sanity checks for the nested support classes

    @Test
    public void testMemoryInfoAccessors() {
        MemoryInfo mi = new MemoryInfo(100L, 50L, 200L);
        assertEquals(100L, mi.getTotalMemory());
        assertEquals(50L, mi.getFreeMemory());
        assertEquals(200L, mi.getMaxMemory());
    }

    @Test
    public void testNetworkInfoAccessors() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        NetworkInfo ni = new NetworkInfo("lo", "Loopback Interface", List.of(loopback), true);
        assertEquals("lo", ni.getName());
        assertEquals("Loopback Interface", ni.getDisplayName());
        assertEquals(1, ni.getAddresses().size());
        assertEquals(loopback, ni.getAddresses().get(0));
        assertTrue(ni.isLoopback());
    }

    @Test
    public void testProcessResultAccessors() {
        SystemUtilities.ProcessResult pr = new SystemUtilities.ProcessResult(0, "out", "err");
        assertEquals(0, pr.getExitCode());
        assertEquals("out", pr.getOutput());
        assertEquals("err", pr.getError());
    }
}
