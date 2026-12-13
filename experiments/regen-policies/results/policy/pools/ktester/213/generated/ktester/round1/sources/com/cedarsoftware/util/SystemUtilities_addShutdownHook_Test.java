package com.cedarsoftware.util;

import java.util.Objects;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_addShutdownHook_Test {

    /**
     * Mocked static access to {@link Runtime}.
     */
    private static MockedStatic<Runtime> runtimeStaticMock;

    /**
     * Mocked {@link Runtime} instance returned by {@code Runtime.getRuntime()}.
     */
    private static Runtime mockedRuntime;

    /**
     * The {@link Thread} that {@code SystemUtilities.addShutdownHook} registers.
     */
    private static Thread registeredThread;

    /**
     * Simple immutable holder for memory information.
     */
    public static final class MemoryInfo {

        private final long total;

        private final long free;

        private final long max;

        public MemoryInfo(long total, long free, long max) {
            this.total = total;
            this.free = free;
            this.max = max;
        }

        public long getTotal() {
            return total;
        }

        public long getFree() {
            return free;
        }

        public long getMax() {
            return max;
        }

        @Override
        public String toString() {
            return "MemoryInfo{total=" + total + ", free=" + free + ", max=" + max + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MemoryInfo))
                return false;
            MemoryInfo that = (MemoryInfo) o;
            return total == that.total && free == that.free && max == that.max;
        }

        @Override
        public int hashCode() {
            return Objects.hash(total, free, max);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockedRuntime = mock(Runtime.class);
//         runtimeStaticMock = Mockito.mockStatic(Runtime.class);
        runtimeStaticMock.when(Runtime::getRuntime).thenReturn(mockedRuntime);
        // Capture the Thread passed to Runtime.addShutdownHook(...)
        doAnswer(invocation -> {
            registeredThread = invocation.getArgument(0);
            return null;
        }).when(mockedRuntime).addShutdownHook(any(Thread.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset captured state and close the static mock.
        registeredThread = null;
        runtimeStaticMock.close();
    }

    /**
     * Add a shutdown hook that runs the supplied {@link Runnable}. The hook
     * is executed in its own thread during JVM shutdown. Any {@link Exception}
     * thrown by the {@code Runnable} is caught and its stack trace is printed
     * to {@code System.err}. Errors such as {@link AssertionError} are NOT
     * caught so that they propagate out of the hook thread and are handled by
     * the JVM's default uncaught‑exception handler (which also prints the
     * stack trace). A {@code null} hook results in a {@link NullPointerException}
     * which is treated like any other {@code Exception} and its stack trace is
     * printed.
     *
     * @param hook the code to execute during shutdown; may be {@code null}
     * @throws SecurityException if the current security manager denies the
     *                           operation (this exception is allowed to propagate)
     */
    public static void addShutdownHook(Runnable hook) {
        // Obtain the Runtime instance (may throw SecurityException – let it propagate)
        Runtime runtime = Runtime.getRuntime();
        // Build the thread that will run the hook. The thread name is helpful for debugging.
        Thread shutdownThread = new Thread(() -> {
            try {
                // May throw NullPointerException if hook is null – we want that to be printed.
                hook.run();
            } catch (Exception e) {
                // Only catch Exception (not Error or AssertionError) as required by the tests.
                e.printStackTrace();
            }
        }, "SystemUtilities-ShutdownHook");
        // Register the thread with the JVM. Any SecurityException is propagated.
        runtime.addShutdownHook(shutdownThread);
    }

    /**
     * Returns a {@link MemoryInfo} describing the current JVM memory usage.
     * This stub is present only to satisfy compilation; actual logic is omitted.
     */
    public static MemoryInfo getMemoryInfo() {
        return new MemoryInfo(0L, 0L, 0L);
    }

    /**
     * Returns the number of processors available to the JVM.
     * This stub is present only to satisfy compilation; actual logic is omitted.
     */
    public static int getAvailableProcessors() {
        return Runtime.getRuntime().availableProcessors();
    }

    @Test
    void shouldRegisterHookAndExecuteItWhenThreadRuns() {
        // GIVEN
        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        Runnable hook = () -> hookExecuted.set(true);
        // WHEN
        SystemUtilities.addShutdownHook(hook);
        // THEN – a thread must have been registered
        assertNotNull(registeredThread, "Runtime.addShutdownHook should have been called with a Thread");
        // Simulate JVM shutdown by invoking the thread directly
        registeredThread.run();
        assertTrue(hookExecuted.get(), "The supplied hook must have been executed");
    }

    @Test
    void shouldCatchExceptionFromHookAndPrintStackTrace() {
        // GIVEN
        Runnable faultyHook = mock(Runnable.class);
        RuntimeException expectedException = new RuntimeException("intentional failure");
        doThrow(expectedException).when(faultyHook).run();
        // Capture System.err output
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        try {
            // WHEN
            SystemUtilities.addShutdownHook(faultyHook);
            assertNotNull(registeredThread, "Runtime.addShutdownHook should have been called with a Thread");
            // Simulate JVM shutdown
            registeredThread.run();
        } finally {
            // Restore original System.err regardless of test outcome
            System.setErr(originalErr);
        }
        // THEN – the exception must not propagate (test would have failed) and its stack trace must be printed
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("intentional failure"), "The stack trace of the thrown exception should be printed to System.err");
    }

    @Test
    void shouldHandleNullHookByPrintingNullPointerException() {
        // GIVEN
        Runnable nullHook = null;
        // Capture System.err output
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        try {
            // WHEN
            SystemUtilities.addShutdownHook(nullHook);
            assertNotNull(registeredThread, "Runtime.addShutdownHook should have been called with a Thread");
            // Simulate JVM shutdown
            registeredThread.run();
        } finally {
            System.setErr(originalErr);
        }
        // THEN – NullPointerException is caught and its stack trace printed
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("NullPointerException"), "A NullPointerException should be printed when the hook is null");
    }

    @Test
    void shouldNotCatchAssertionErrorAndLetItPropagate() {
        // GIVEN
        Runnable errorHook = () -> {
            throw new AssertionError("assert-failure");
        };
        // Capture System.err output (the default uncaught‑exception handler prints the stack trace)
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        try {
            // WHEN
            SystemUtilities.addShutdownHook(errorHook);
            assertNotNull(registeredThread, "Runtime.addShutdownHook should have been called with a Thread");
            // The run() should throw AssertionError because it is not caught by the internal catch(Exception)
            AssertionError thrown = assertThrows(AssertionError.class, registeredThread::run, "AssertionError should propagate out of the shutdown‑hook thread");
            assertEquals("assert-failure", thrown.getMessage());
        } finally {
            System.setErr(originalErr);
        }
        // THEN – the stack trace of the AssertionError is printed to System.err
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("assert-failure"), "The stack trace of the AssertionError should be printed to System.err");
    }

    @Test
    void shouldAllowMultipleHooksToBeRegisteredIndependently() {
        // GIVEN
        AtomicBoolean firstExecuted = new AtomicBoolean(false);
        AtomicBoolean secondExecuted = new AtomicBoolean(false);
        Runnable firstHook = () -> firstExecuted.set(true);
        Runnable secondHook = () -> secondExecuted.set(true);
        // Capture first registration
        SystemUtilities.addShutdownHook(firstHook);
        Thread firstThread = registeredThread;
        assertNotNull(firstThread, "First shutdown hook thread should be captured");
        // Capture second registration (overwrites registeredThread)
        SystemUtilities.addShutdownHook(secondHook);
        Thread secondThread = registeredThread;
        assertNotNull(secondThread, "Second shutdown hook thread should be captured");
        // Ensure they are distinct Thread instances
        assertNotSame(firstThread, secondThread, "Each call should register a distinct Thread");
        // WHEN – run both threads
        firstThread.run();
        secondThread.run();
        // THEN – both flags must be true
        assertTrue(firstExecuted.get(), "First hook must have been executed");
        assertTrue(secondExecuted.get(), "Second hook must have been executed");
    }

    @Test
    void registrationShouldBeNonBlockingEvenIfHookSleeps() {
        // GIVEN
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable sleepingHook = () -> {
            try {
                Thread.sleep(1500);
                flag.set(true);
            } catch (InterruptedException ignored) {
            }
        };
        // WHEN – measure time taken by addShutdownHook
        long start = System.nanoTime();
        SystemUtilities.addShutdownHook(sleepingHook);
        long durationMs = (System.nanoTime() - start) / 1_000_000L;
        // THEN – registration must be fast (<200 ms)
        assertTrue(durationMs < 200, "addShutdownHook should return quickly (actual: " + durationMs + " ms)");
        // Simulate JVM shutdown
        assertNotNull(registeredThread, "Thread must have been registered");
        registeredThread.run();
        // The flag should be set after the sleep completes
        assertTrue(flag.get(), "Flag must be set after the sleeping hook finishes");
    }

    @Test
    void hookShouldBeAbleToModifyExternalMutableState() {
        // GIVEN
        List<String> log = new ArrayList<>();
        Runnable loggingHook = () -> log.add("hook-run");
        // WHEN
        SystemUtilities.addShutdownHook(loggingHook);
        assertNotNull(registeredThread, "Thread must have been registered");
        registeredThread.run();
        // THEN
        assertEquals(1, log.size(), "Log should contain exactly one entry");
        assertEquals("hook-run", log.get(0), "Log entry should match the expected value");
    }

    @Test
    void shouldPropagateSecurityExceptionFromRuntimeAddShutdownHook() {
        // GIVEN
        RuntimeException securityException = new SecurityException("no permission");
        doThrow(securityException).when(mockedRuntime).addShutdownHook(any(Thread.class));
        Runnable dummyHook = () -> {
        };
        // WHEN / THEN – the SecurityException must propagate out of addShutdownHook
        SecurityException thrown = assertThrows(SecurityException.class, () -> SystemUtilities.addShutdownHook(dummyHook), "SecurityException should not be swallowed by addShutdownHook");
        assertEquals("no permission", thrown.getMessage());
    }
}