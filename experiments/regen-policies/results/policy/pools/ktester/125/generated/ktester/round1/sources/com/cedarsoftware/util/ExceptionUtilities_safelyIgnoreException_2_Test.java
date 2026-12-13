package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_2_Test {

    @Mock
    private Runnable mockRunnable;

    private AutoCloseable mocks;

    /**
     * Custom unchecked {@link Throwable} (does NOT extend RuntimeException).
     */
    private static class MyThrowable extends Throwable {

        MyThrowable(String message) {
            super(message);
        }
    }

    /**
     * Custom checked exception used for the sneaky‑throw test.
     */
    private static class MyCheckedException extends Exception {

        MyCheckedException(String message) {
            super(message);
        }
    }

    /**
     * A {@link Throwable} whose constructor deliberately throws a
     * {@link RuntimeException}. This simulates a failure while constructing
     * the exception object itself.
     */
    private static class BadThrowable extends Throwable {

        BadThrowable() {
            super("bad");
            throw new RuntimeException("constructor failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid interference between tests.
        reset(mockRunnable);
        // Close the Mockito session.
        mocks.close();
    }

    private static Stream<Arguments> additionalScenarios() {
        // 1. side‑effect before exception
        AtomicBoolean flagBeforeException = new AtomicBoolean(false);
        Runnable sideEffectThenException = () -> {
            flagBeforeException.set(true);
            throw new RuntimeException("after flag");
        };
        // 2. custom unchecked Throwable (MyThrowable extends Throwable)
        Runnable customThrowable = () -> sneakyThrow(new MyThrowable("custom"));
        // 3. explicit NullPointerException
        Runnable explicitNPE = () -> {
            throw new NullPointerException("explicit NPE");
        };
        // 4. StackOverflowError
        Runnable stackOverflow = () -> {
            throw new StackOverflowError("stack overflow");
        };
        // 5. runnable that catches its own exception internally
        Runnable internalCatch = () -> {
            try {
                throw new IllegalStateException("internal");
            } catch (IllegalStateException ignored) {
                // swallow deliberately
            }
        };
        return Stream.of(Arguments.of("Side‑effect before exception (flag should stay true)", sideEffectThenException, flagBeforeException), Arguments.of("Custom unchecked Throwable (MyThrowable) is ignored", customThrowable, null), Arguments.of("Explicit NullPointerException is ignored", explicitNPE, null), Arguments.of("StackOverflowError is ignored", stackOverflow, null), Arguments.of("Runnable that handles its own exception internally", internalCatch, null));
    }

    private static Stream<Arguments> edgeErrorScenarios() throws Exception {
        // 1. OutOfMemoryError
        Runnable oom = () -> {
            throw new OutOfMemoryError("simulated OOM");
        };
        // 2. ThreadDeath
        Runnable threadDeath = () -> {
            throw new ThreadDeath();
        };
        // 3. LinkageError
        Runnable linkageError = () -> {
            throw new LinkageError("broken link");
        };
        // 4. Sneaky‑throw of a checked exception
        Runnable sneakyChecked = () -> sneakyThrow(new MyCheckedException("checked"));
        // 5. Custom Throwable whose constructor throws RuntimeException
        Runnable ctorThrows = () -> {
            // Use sneakyThrow to avoid compile‑time checking of BadThrowable (a checked Throwable).
            // The constructor itself will throw a RuntimeException, which is what we want to test.
            sneakyThrow(new BadThrowable());
        };
        return Stream.of(Arguments.of("OutOfMemoryError is ignored", oom), Arguments.of("ThreadDeath is ignored", threadDeath), Arguments.of("LinkageError is ignored", linkageError), Arguments.of("Sneaky‑throw of a checked exception is ignored", sneakyChecked), Arguments.of("Custom Throwable with failing constructor is ignored", ctorThrows));
    }

    @Test
    void safelyIgnoreException_runsRunnableWhenNoException() {
        // GIVEN – a runnable that does nothing (no exception)
        doNothing().when(mockRunnable).run();
        // WHEN – the utility method is invoked
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(mockRunnable));
        // THEN – the runnable should have been executed exactly once
        verify(mockRunnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_swallowsRuntimeException() {
        // GIVEN – a runnable that throws a RuntimeException
        doThrow(new IllegalArgumentException("boom")).when(mockRunnable).run();
        // WHEN – the utility method is invoked
        // THEN – no exception should escape the call
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(mockRunnable));
        // AND – the runnable should still have been invoked
        verify(mockRunnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_swallowsError() {
        // GIVEN – a runnable that throws an Error (e.g., AssertionError)
        doThrow(new AssertionError("assertion failure")).when(mockRunnable).run();
        // WHEN – the utility method is invoked
        // THEN – the Error is ignored and not re‑thrown
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(mockRunnable));
        // AND – the runnable was called
        verify(mockRunnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_nullRunnableIsIgnored() {
        // GIVEN – a null runnable
        Runnable nullRunnable = null;
        // WHEN / THEN – method must not throw any exception (it will catch the NPE)
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(nullRunnable));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalScenarios")
    void safelyIgnoreException_additionalScenarios(String description, Runnable runnable, AtomicBoolean sideEffectFlag) {
        // WHEN – invoke the utility method
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        // THEN – if a side‑effect flag was supplied, verify its state
        if (sideEffectFlag != null) {
            assertTrue(sideEffectFlag.get(), "Side‑effect flag should be true after execution for: " + description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeErrorScenarios")
    void safelyIgnoreException_edgeErrorScenarios(String description, Runnable runnable) {
        // WHEN – invoke the utility method
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    /**
     * Sneaky‑throw technique that bypasses Java's checked‑exception
     * compile‑time restrictions.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        // rely on type erasure to throw any Throwable unchecked
        throw (T) t;
    }
}
