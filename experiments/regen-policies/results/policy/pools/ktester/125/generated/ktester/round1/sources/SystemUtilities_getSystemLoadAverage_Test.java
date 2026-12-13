package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.management.ManagementFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.management.OperatingSystemMXBean;
import java.security.Permission;
import java.util.Properties;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getSystemLoadAverage_Test {

    /**
     * Supplies a range of values required by the JSON test‑case description.
     */
    private static Stream<Arguments> loadAverageProvider() {
        return Stream.of(// typical positive load
        Arguments.of(0.75), // zero load
        Arguments.of(0.0), // unavailable load
        Arguments.of(-1.0), // extreme high load
        Arguments.of(20.0), // NaN propagation
        Arguments.of(Double.NaN));
    }

    @Test
    void testGetSystemLoadAverageReturnsValidValue() {
        // When the operating system provides a load average, the value is >= 0.
        // If the platform does not support it, the JDK returns -1.0.
        double loadAvg = SystemUtilities.getSystemLoadAverage();
        // The method must never return NaN or infinite values.
        assertFalse(Double.isNaN(loadAvg), "Load average should not be NaN");
        assertFalse(Double.isInfinite(loadAvg), "Load average should not be infinite");
        // Acceptable range according to the JDK contract.
        assertTrue(loadAvg >= -1.0, "Load average should be >= -1.0 ( -1 indicates not available )");
    }

    @Test
    void testGetSystemLoadAverageIsConsistentWithinProcess() {
        // Use a fixed mock value to ensure deterministic behaviour
        try (MockedStatic<ManagementFactory> mockedFactory = mockStatic(ManagementFactory.class)) {
            OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
            when(osBean.getSystemLoadAverage()).thenReturn(1.23);
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
            double first = SystemUtilities.getSystemLoadAverage();
            double second = SystemUtilities.getSystemLoadAverage();
            assertEquals(1.23, first, "First call should return the mocked value");
            assertEquals(1.23, second, "Second call should return the same mocked value");
        }
    }

    /* --------------------------------------------------------------
     *  Parameterised tests covering the different expected return values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => mockValue={0}")
    @MethodSource("loadAverageProvider")
    void testGetSystemLoadAverageWithMockedValues(double mockValue) {
        // Mock the static call to ManagementFactory and the underlying MXBean
        try (MockedStatic<ManagementFactory> mockedFactory = mockStatic(ManagementFactory.class)) {
            OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
            when(osBean.getSystemLoadAverage()).thenReturn(mockValue);
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
            double result = SystemUtilities.getSystemLoadAverage();
            // NaN must be propagated unchanged
            if (Double.isNaN(mockValue)) {
                assertTrue(Double.isNaN(result), "Expected NaN to be propagated");
            } else {
                assertEquals(mockValue, result, "The wrapper should return exactly the value supplied by the MXBean");
            }
            // The contract forbids infinite values
            assertFalse(Double.isInfinite(result), "Load average must never be infinite");
        }
    }

    /* --------------------------------------------------------------
     *  Thread‑safety under concurrency
     * -------------------------------------------------------------- */
    @Test
    void testGetSystemLoadAverageThreadSafety() throws Exception {
        final double mockedValue = 2.5;
        try (MockedStatic<ManagementFactory> mockedFactory = mockStatic(ManagementFactory.class)) {
            OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
            when(osBean.getSystemLoadAverage()).thenReturn(mockedValue);
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
            int threadCount = 20;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch startLatch = new CountDownLatch(1);
            CompletableFuture<Void>[] futures = new CompletableFuture[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = CompletableFuture.runAsync(() -> {
                    try {
                        // synchronize start
                        startLatch.await();
                        double v = SystemUtilities.getSystemLoadAverage();
                        // each invocation must return a valid value (the mocked one)
                        assertEquals(mockedValue, v, "Concurrent call returned unexpected value");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, executor);
            }
            // Release all threads simultaneously
            startLatch.countDown();
            // Wait for all tasks to finish, propagating any assertion errors
            CompletableFuture.allOf(futures).get(5, TimeUnit.SECONDS);
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------------------
     *  Verify no side‑effects on system properties
     * -------------------------------------------------------------- */
    @Test
    void testGetSystemLoadAverageDoesNotAlterSystemProperties() {
        // Capture a snapshot of the relevant system properties
        Properties before = (Properties) System.getProperties().clone();
        // Normal execution (no mocking – uses the real MXBean)
        SystemUtilities.getSystemLoadAverage();
        Properties after = System.getProperties();
        assertEquals(before.getProperty("os.name"), after.getProperty("os.name"));
        assertEquals(before.getProperty("java.version"), after.getProperty("java.version"));
        assertEquals(before.getProperty("user.home"), after.getProperty("user.home"));
        assertEquals(before.getProperty("java.io.tmpdir"), after.getProperty("java.io.tmpdir"));
    }

    /* --------------------------------------------------------------
     *  SecurityManager restriction – expect SecurityException
     * -------------------------------------------------------------- */
    @Test
    void testGetSystemLoadAverageSecurityManagerDenial() {
        // Install a SecurityManager that denies access to the MXBean
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Deny any permission that mentions "management"
                if (perm.getName().contains("management")) {
                    throw new SecurityException("Access to ManagementFactory denied by test SecurityManager");
                }
                // otherwise allow
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                // allow everything else
            }
        });
        try (MockedStatic<ManagementFactory> ignored = mockStatic(ManagementFactory.class)) {
            // The static mock is not used because the SecurityManager will block the call
            assertThrows(SecurityException.class, SystemUtilities::getSystemLoadAverage, "Expected SecurityException when access to MXBean is denied");
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------
     *  Wrapper correctness – direct comparison with the MXBean
     * -------------------------------------------------------------- */
    @Test
    void testWrapperReturnsExactlyWhatMXBeanProvides() {
        try (MockedStatic<ManagementFactory> mockedFactory = mockStatic(ManagementFactory.class)) {
            OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
            when(osBean.getSystemLoadAverage()).thenReturn(3.14);
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
            double fromUtility = SystemUtilities.getSystemLoadAverage();
            double fromMXBean = ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
            assertEquals(fromMXBean, fromUtility, "Utility method must return the exact value from the underlying MXBean");
        }
    }

    /* --------------------------------------------------------------
     *  Value range sanity – ensure result stays inside double limits
     * -------------------------------------------------------------- */
    @Test
    void testReturnedValueIsWithinDoubleRange() {
        try (MockedStatic<ManagementFactory> mockedFactory = mockStatic(ManagementFactory.class)) {
            OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
            // Use a value that is clearly inside the finite double range
            when(osBean.getSystemLoadAverage()).thenReturn(0.123456);
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
            double result = SystemUtilities.getSystemLoadAverage();
            assertTrue(result == -1.0 || Double.isNaN(result) || (result >= Double.MIN_VALUE && result <= Double.MAX_VALUE), "Result must be -1.0, NaN, or a finite double within the representable range");
        }
    }
}
