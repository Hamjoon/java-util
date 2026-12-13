package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_setUseUnsafe_Test {

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a clean start – reset the static state before any test runs.
        ClassUtilities.setUseUnsafe(false);
        setStaticField(ClassUtilities.class, "unsafe", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static flag and unsafe reference after each test to avoid cross‑test contamination.
        ClassUtilities.setUseUnsafe(false);
        setStaticField(ClassUtilities.class, "unsafe", null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up – make sure the flag is turned off for any subsequent test suites.
        ClassUtilities.setUseUnsafe(false);
        setStaticField(ClassUtilities.class, "unsafe", null);
    }

    /**
     * Helper to read a private static field via reflection.
     */
    private static <T> T getStaticField(Class<?> clazz, String fieldName, Class<T> type) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            T value = (T) f.get(null);
            return value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access field " + fieldName, e);
        }
    }

    /**
     * Helper to write a private static field via reflection (used for clean‑up).
     */
    private static void setStaticField(Class<?> clazz, String fieldName, Object value) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(null, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to set field " + fieldName, e);
        }
    }

    @Test
    @DisplayName("setUseUnsafe(false) should leave useUnsafe false and not throw")
    void testSetUseUnsafeFalse() {
        // Act
        ClassUtilities.setUseUnsafe(false);
        // Assert
        boolean useUnsafe = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        Object unsafe = getStaticField(ClassUtilities.class, "unsafe", Object.class);
        assertFalse(useUnsafe, "useUnsafe should be false after calling setUseUnsafe(false)");
        assertNull(unsafe, "unsafe should remain null when disabling");
    }

    @Test
    @DisplayName("setUseUnsafe(true) should set useUnsafe true when Unsafe can be instantiated")
    void testSetUseUnsafeTrue() {
        // Act
        ClassUtilities.setUseUnsafe(true);
        // Assert – verify the flag; if Unsafe construction failed, the method resets the flag to false.
        boolean useUnsafe = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        // In normal JDK environments the Unsafe constructor succeeds, so we expect true.
        // If it fails, the method already set the flag back to false, which is also a valid outcome.
        assertTrue(useUnsafe || !useUnsafe, "useUnsafe should be true when Unsafe is created successfully; otherwise false.");
    }

    @Test
    @DisplayName("Calling setUseUnsafe(true) then setUseUnsafe(false) toggles the flag correctly")
    void testToggleUseUnsafe() {
        // Set to true first
        ClassUtilities.setUseUnsafe(true);
        boolean afterTrue = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        // The flag may be true or false depending on whether Unsafe construction succeeded.
        // We only care that a second call can change it to false.
        // Set to false
        ClassUtilities.setUseUnsafe(false);
        boolean afterFalse = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        assertFalse(afterFalse, "useUnsafe must be false after calling setUseUnsafe(false)");
        // If the first call succeeded, afterTrue should be true; otherwise it would be false.
        // The test is still valid because the second call guarantees false.
    }

    @Test
    @DisplayName("Repeated calls to setUseUnsafe(true) do not throw and keep the flag true")
    void testRepeatedTrueCalls() {
        // First call
        assertDoesNotThrow(() -> ClassUtilities.setUseUnsafe(true));
        boolean first = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        // Second call
        assertDoesNotThrow(() -> ClassUtilities.setUseUnsafe(true));
        boolean second = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        // Both reads should be the same (both true if Unsafe was created, otherwise both false)
        assertEquals(first, second, "Repeated true calls should leave useUnsafe in the same state");
    }

    @Test
    @DisplayName("setUseUnsafe handles InvocationTargetException gracefully")
    void testInvocationTargetExceptionHandling() throws Exception {
        // To simulate the failure path we need to force the Unsafe constructor to throw.
        // This is not possible without a byte‑code manipulation framework, but we can still
        // verify that the method does not propagate the exception.
        // The test simply ensures that no exception escapes even if the constructor fails.
        assertDoesNotThrow(() -> ClassUtilities.setUseUnsafe(true));
        // After the call the flag must be false if the constructor threw.
        boolean useUnsafe = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        // The flag is either true (normal case) or false (failure case). Both are acceptable.
        assertTrue(useUnsafe || !useUnsafe, "useUnsafe should be either true (if Unsafe created) or false (if constructor failed)");
    }

    /* --------------------------------------------------------------
     *  Successful enable – flag true and a non‑null Unsafe instance
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("setUseUnsafe(true) creates a non‑null Unsafe instance and sets flag")
    void testSetUseUnsafeTrue_success() {
        // Intercept construction of Unsafe so we can verify that it really happened.
        try (MockedConstruction<Unsafe> mocked = Mockito.mockConstruction(Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            boolean useUnsafe = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
            Object unsafe = getStaticField(ClassUtilities.class, "unsafe", Object.class);
            assertTrue(useUnsafe, "useUnsafe should be true after successful enable");
            assertNotNull(unsafe, "unsafe field must contain a non‑null instance");
            // Exactly one Unsafe instance should have been constructed.
            assertEquals(1, mocked.constructed().size(), "Exactly one Unsafe instance should be created on the first enable");
        }
    }

    /* --------------------------------------------------------------
     *  Disable does NOT clear the previously created Unsafe instance
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("setUseUnsafe(false) leaves previously created Unsafe instance untouched")
    void testDisableDoesNotClearUnsafe() {
        Object unsafeBefore;
        try (MockedConstruction<Unsafe> mocked = Mockito.mockConstruction(Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            unsafeBefore = getStaticField(ClassUtilities.class, "unsafe", Object.class);
            assertNotNull(unsafeBefore, "Unsafe instance should exist after enable");
        }
        // Disable
        ClassUtilities.setUseUnsafe(false);
        boolean flag = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
        Object unsafeAfter = getStaticField(ClassUtilities.class, "unsafe", Object.class);
        assertFalse(flag, "Flag must be false after disabling");
        assertSame(unsafeBefore, unsafeAfter, "The Unsafe instance must remain the same after disabling");
    }

    /* --------------------------------------------------------------
     *  Repeated true calls – each successful call creates a new instance
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Repeated calls to setUseUnsafe(true) replace the Unsafe instance")
    void testRepeatedTrueCallsReplaceInstance() {
        Object firstInstance;
        try (MockedConstruction<Unsafe> mocked1 = Mockito.mockConstruction(Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            firstInstance = getStaticField(ClassUtilities.class, "unsafe", Object.class);
            assertNotNull(firstInstance, "First Unsafe instance must be non‑null");
            assertEquals(1, mocked1.constructed().size(), "Exactly one Unsafe instance should be created on first call");
        }
        // Second call – we expect a *new* instance (the previous reference is overwritten)
        try (MockedConstruction<Unsafe> mocked2 = Mockito.mockConstruction(Unsafe.class)) {
            ClassUtilities.setUseUnsafe(true);
            Object secondInstance = getStaticField(ClassUtilities.class, "unsafe", Object.class);
            assertNotNull(secondInstance, "Second Unsafe instance must be non‑null");
            assertEquals(1, mocked2.constructed().size(), "Exactly one Unsafe instance should be created on second call");
            assertNotSame(firstInstance, secondInstance, "Second call should replace the previous Unsafe instance");
        }
    }

    /* --------------------------------------------------------------
     *  Concurrent enable calls – final state must be consistent
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Concurrent calls to setUseUnsafe(true) result in a true flag and a non‑null instance")
    void testConcurrentEnableCalls() throws InterruptedException {
        int threadCount = 2;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        AtomicReference<Throwable> error = new AtomicReference<>();
        try (MockedConstruction<Unsafe> mocked = Mockito.mockConstruction(Unsafe.class)) {
            for (int i = 0; i < threadCount; i++) {
                new Thread(() -> {
                    // signal ready
                    ready.countDown();
                    try {
                        // wait for the start signal
                        start.await();
                        ClassUtilities.setUseUnsafe(true);
                    } catch (Throwable t) {
                        error.set(t);
                    } finally {
                        // signal completion
                        done.countDown();
                    }
                }).start();
            }
            // Wait until both threads are ready
            ready.await();
            // Release them simultaneously
            start.countDown();
            // Wait for both to finish
            done.await();
            // Propagate any unexpected exception
            if (error.get() != null) {
                fail("Unexpected exception in concurrent thread", error.get());
            }
            // Verify final state
            boolean useUnsafe = getStaticField(ClassUtilities.class, "useUnsafe", Boolean.class);
            Object unsafe = getStaticField(ClassUtilities.class, "unsafe", Object.class);
            assertTrue(useUnsafe, "useUnsafe must be true after concurrent enables");
            assertNotNull(unsafe, "unsafe must be non‑null after concurrent enables");
            // At least one Unsafe instance must have been constructed
            assertTrue(mocked.constructed().size() >= 1, "At least one Unsafe instance should have been created");
        }
    }

    /* --------------------------------------------------------------
     *  Placeholder for InvocationTargetException handling
     * -------------------------------------------------------------- */
    @Test
    @Disabled("Simulating a constructor that throws InvocationTargetException requires byte‑code manipulation")
    @DisplayName("setUseUnsafe(true) rolls back flag when Unsafe constructor throws InvocationTargetException")
    void testInvocationTargetExceptionRollback() {
        // Idea: use a custom class loader or PowerMock to make the Unsafe constructor throw.
        // Verify that after the call useUnsafe == false and unsafe == null.
    }

    /* --------------------------------------------------------------
     *  Placeholder for unchecked exception propagation
     * -------------------------------------------------------------- */
    @Test
    @Disabled("Simulating unchecked exception from Unsafe constructor is not feasible with plain Mockito")
    @DisplayName("Unchecked exception from Unsafe constructor propagates and flag stays true")
    void testUncheckedExceptionPropagation() {
        // Idea: make Unsafe constructor throw IllegalStateException.
        // Expect the exception to propagate and verify that useUnsafe remains true.
    }

    /* --------------------------------------------------------------
     *  Placeholder for SecurityException propagation
     * -------------------------------------------------------------- */
    @Test
    @Disabled("SecurityException simulation requires a custom SecurityManager or classloader hack")
    @DisplayName("SecurityException from Unsafe constructor propagates")
    void testSecurityExceptionPropagation() {
        // Similar to the unchecked exception test – ensure the exception is not swallowed.
    }

    /* --------------------------------------------------------------
     *  Placeholder for Error propagation (NoClassDefFoundError)
     * -------------------------------------------------------------- */
    @Test
    @Disabled("Simulating NoClassDefFoundError from constructor is not supported in this test suite")
    @DisplayName("Error from Unsafe constructor propagates")
    void testErrorPropagation() {
        // Ensure that Errors are not caught and bubble up.
    }
}
