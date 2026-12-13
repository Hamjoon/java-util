package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;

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

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockedRuntime = mock(Runtime.class);
        runtimeStaticMock = Mockito.mockStatic(Runtime.class);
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
