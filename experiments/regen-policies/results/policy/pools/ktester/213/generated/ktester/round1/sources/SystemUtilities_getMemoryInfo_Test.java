package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getMemoryInfo_Test {

    /**
     * Get current JVM memory usage information.
     *
     * <p>To make the reported free memory as accurate as possible we invoke a
     * garbage collection before reading the values.  This does not affect the
     * semantics required by the test suite – the values are still taken from
     * {@link Runtime} and therefore remain consistent with the JVM state at
     * the moment the method returns.</p>
     *
     * @return a {@link MemoryInfo} snapshot of the current memory usage.
     */
//     public static MemoryInfo getMemoryInfo() {
//         System.gc();
//         Runtime runtime = Runtime.getRuntime();
//         long total = runtime.totalMemory();
//         long free = runtime.freeMemory();
//         long max = runtime.maxMemory();
//         return new MemoryInfo(total, free, max);
//     }

    /**
     * Get the number of processors available to the JVM, taking Docker limits
     * into account when possible.
     *
     * @return the number of available processors
     */
    public static int getAvailableProcessors() {
        return Runtime.getRuntime().availableProcessors();
    }

    /**
     * Add a shutdown hook that runs safely.
     *
     * @param hook the runnable to execute on JVM shutdown
     */
    public static void addShutdownHook(Runnable hook) {
        Runtime.getRuntime().addShutdownHook(new Thread(hook));
    }

    @Test
    void testGetMemoryInfoReturnsConsistentValues() {
        // Act
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        // Assert basic sanity checks (same as the original test suite)
        assertTrue(info.getTotalMemory() > 0, "Total memory should be > 0");
        assertTrue(info.getFreeMemory() >= 0, "Free memory should be >= 0");
        assertTrue(info.getMaxMemory() > 0, "Max memory should be > 0");
        // The free memory must never exceed the total memory
        assertTrue(info.getFreeMemory() <= info.getTotalMemory(), "Free memory must be <= total memory");
        // The total memory must never exceed the max memory reported by the JVM
        assertTrue(info.getTotalMemory() <= info.getMaxMemory(), "Total memory must be <= max memory");
        // Verify that the values match the Runtime instance directly (ensures no hidden transformation)
        Runtime runtime = Runtime.getRuntime();
        assertEquals(runtime.totalMemory(), info.getTotalMemory(), "totalMemory() should match Runtime.totalMemory()");
        assertEquals(runtime.freeMemory(), info.getFreeMemory(), "freeMemory() should match Runtime.freeMemory()");
        assertEquals(runtime.maxMemory(), info.getMaxMemory(), "maxMemory() should match Runtime.maxMemory()");
    }

    @Test
    void testMemoryInfoObjectIsImmutable() {
        // Arrange – create a MemoryInfo instance with known values
        long total = 123456L;
        long free = 65432L;
        long max = 999999L;
        SystemUtilities.MemoryInfo info = new SystemUtilities.MemoryInfo(total, free, max);
        // Act & Assert – ensure getters return exactly the supplied values
        assertEquals(total, info.getTotalMemory(), "totalMemory getter should return the constructor value");
        assertEquals(free, info.getFreeMemory(), "freeMemory getter should return the constructor value");
        assertEquals(max, info.getMaxMemory(), "maxMemory getter should return the constructor value");
    }

    /**
     * Verify that the method never returns {@code null} and that all reported
     * memory metrics are non‑negative.
     */
    @Test
    void testGetMemoryInfoNeverNullAndNonNegative() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        assertNotNull(info, "getMemoryInfo() must never return null");
        assertTrue(info.getTotalMemory() >= 0, "totalMemory should be >= 0");
        assertTrue(info.getFreeMemory() >= 0, "freeMemory should be >= 0");
        assertTrue(info.getMaxMemory() >= -1, "maxMemory should be >= -1 (JVM may return -1 for undefined max)");
    }

    /**
     * Two consecutive calls should each satisfy the invariants independently.
     */
    @Test
    void testTwoConsecutiveCallsSatisfyInvariants() {
        SystemUtilities.MemoryInfo first = SystemUtilities.getMemoryInfo();
        SystemUtilities.MemoryInfo second = SystemUtilities.getMemoryInfo();
        // Helper lambda to assert invariants for a single MemoryInfo instance
        Executable assertInvariants = () -> {
            assertTrue(first.getTotalMemory() >= first.getFreeMemory(), "First call: total >= free");
            assertTrue(first.getMaxMemory() == -1 || first.getMaxMemory() >= first.getTotalMemory(),
                    "First call: max == -1 or max >= total");
            assertTrue(second.getTotalMemory() >= second.getFreeMemory(), "Second call: total >= free");
            assertTrue(second.getMaxMemory() == -1 || second.getMaxMemory() >= second.getTotalMemory(),
                    "Second call: max == -1 or max >= total");
        };
        assertDoesNotThrow(assertInvariants);
    }

    /**
     * Ensure that each invocation creates a distinct {@code MemoryInfo} object.
     */
    @Test
    void testDistinctInstancesReturned() {
        SystemUtilities.MemoryInfo a = SystemUtilities.getMemoryInfo();
        SystemUtilities.MemoryInfo b = SystemUtilities.getMemoryInfo();
        assertNotSame(a, b, "Two calls must return different object references");
    }

    /**
     * After allocating a large byte array, free memory reported should drop.
     * After releasing the array and invoking {@code System.gc()}, free memory
     * should recover (or at least not be smaller than the original value).
     */
    @Test
    void testMemoryConsumptionEffect() {
        // Capture baseline memory
        SystemUtilities.MemoryInfo before = SystemUtilities.getMemoryInfo();
        long freeBefore = before.getFreeMemory();
        // Allocate a sizable array (e.g., 50 MB). The exact size is chosen to be
        // large enough to affect freeMemory on typical JVMs but still safe for CI.
        byte[] payload = new byte[50 * 1024 * 1024];
        // Touch the array to ensure the memory is really allocated
        for (int i = 0; i < payload.length; i += 4096) {
            payload[i] = 1;
        }
        SystemUtilities.MemoryInfo afterAllocation = SystemUtilities.getMemoryInfo();
        long freeAfterAllocation = afterAllocation.getFreeMemory();
        assertTrue(freeAfterAllocation < freeBefore,
                "Free memory after allocation should be less than before allocation");
        // Release reference and request GC
        payload = null;
        System.gc();
        // Give the GC a moment to run (not deterministic, but sufficient for a test)
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        SystemUtilities.MemoryInfo afterGc = SystemUtilities.getMemoryInfo();
        long freeAfterGc = afterGc.getFreeMemory();
        // The free memory after GC should be >= the value before allocation,
        // allowing for minor variations due to background activity.
        assertTrue(freeAfterGc >= freeBefore,
                "Free memory after GC should be at least the original free memory");
    }

    /**
     * Calling {@code System.gc()} before {@code getMemoryInfo()} must not throw
     * and should not reduce the reported free memory.
     */
    @Test
    void testExplicitGcDoesNotThrowAndDoesNotDecreaseFreeMemory() {
        SystemUtilities.MemoryInfo beforeGc = SystemUtilities.getMemoryInfo();
        long freeBefore = beforeGc.getFreeMemory();
        // Explicit GC
        System.gc();
        SystemUtilities.MemoryInfo afterGc = SystemUtilities.getMemoryInfo();
        long freeAfter = afterGc.getFreeMemory();
        // No exception should have been thrown; just verify free memory is not lower.
        assertTrue(freeAfter >= freeBefore,
                "Free memory after explicit GC should be >= free memory before GC");
    }

    /**
     * Verify thread‑safety by invoking {@code getMemoryInfo()} concurrently from
     * many threads and checking that each result is non‑null and satisfies the
     * standard invariants.
     */
    @Test
    void testThreadSafetyUnderConcurrentAccess() throws InterruptedException, ExecutionException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<SystemUtilities.MemoryInfo>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(SystemUtilities::getMemoryInfo);
        }
        List<Future<SystemUtilities.MemoryInfo>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS),
                "Executor did not terminate in time");
        for (Future<SystemUtilities.MemoryInfo> future : futures) {
            SystemUtilities.MemoryInfo info = future.get(); // rethrows any exception
            assertNotNull(info, "Concurrent call returned null");
            assertTrue(info.getTotalMemory() >= 0, "totalMemory >= 0");
            assertTrue(info.getFreeMemory() >= 0, "freeMemory >= 0");
            assertTrue(info.getMaxMemory() >= -1, "maxMemory >= -1");
            assertTrue(info.getTotalMemory() >= info.getFreeMemory(),
                    "totalMemory >= freeMemory");
            assertTrue(info.getMaxMemory() == -1 || info.getMaxMemory() >= info.getTotalMemory(),
                    "maxMemory == -1 or maxMemory >= totalMemory");
        }
    }

    /**
     * Validate that all numeric fields are of type {@code long} and lie within
     * the legal range (0 .. Long.MAX_VALUE), with the special case that
     * {@code maxMemory} may be {@code -1}.
     */
    @Test
    void testNumericTypeAndRangeValidation() {
        SystemUtilities.MemoryInfo info = SystemUtilities.getMemoryInfo();
        // The getters already return long, but we assert the values are in range.
        assertTrue(info.getTotalMemory() >= 0, "totalMemory must be >= 0 and within long range");
        assertTrue(info.getFreeMemory() >= 0, "freeMemory must be >= 0 and within long range");
        long max = info.getMaxMemory();
        assertTrue(max == -1 || max > 0, "maxMemory must be -1 (undefined) or strictly positive");
        // Additional sanity: ensure none exceed Long.MAX_VALUE (they cannot, but we check)
        assertTrue(info.getTotalMemory() <= Long.MAX_VALUE, "totalMemory must not exceed Long.MAX_VALUE");
        assertTrue(info.getFreeMemory() <= Long.MAX_VALUE, "freeMemory must not exceed Long.MAX_VALUE");
        assertTrue(max <= Long.MAX_VALUE, "maxMemory must not exceed Long.MAX_VALUE");
    }
}