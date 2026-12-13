package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_2_Test {

    /**
     * Supplies different {@link Throwable} instances for the parameterized test.
     */
    private static Stream<Throwable> throwableProvider() {
        return Stream.of(new RuntimeException("runtime"), new Error("error"), new AssertionError("assertion"), new Throwable("raw"));
    }

    /* --------------------------------------------------------------------- */
    private static void sneakyThrow(Throwable t) {
        ExceptionUtilities_safelyIgnoreException_2_Test.<RuntimeException>sneakyThrow0(t);
    }

    @Test
    void safelyIgnoreException_executesRunnableWhenNoException() {
        // given
        Runnable runnable = mock(Runnable.class);
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        verify(runnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_ignoresUncheckedException() {
        // given
        Runnable runnable = mock(Runnable.class);
        doThrow(new IllegalArgumentException("boom")).when(runnable).run();
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        verify(runnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_ignoresError() {
        // given
        Runnable runnable = mock(Runnable.class);
        doThrow(new OutOfMemoryError("oom")).when(runnable).run();
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        verify(runnable, times(1)).run();
    }

    @Test
    void safelyIgnoreException_propagatesNullPointerExceptionWhenRunnableIsNull() {
        // given
        Runnable runnable = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    /**
     * Verifies that a normal {@link Runnable} is executed and that any
     * side‑effect (setting a flag) persists after the method returns.
     */
    @Test
    void safelyIgnoreException_normalExecution_setsFlag() {
        // given
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable runnable = () -> flag.set(true);
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        assertTrue(flag.get(), "Flag should be true after successful execution");
    }

    /**
     * Ensures that a {@link RuntimeException} thrown after a side‑effect is
     * swallowed, while the side‑effect remains.
     */
    @Test
    void safelyIgnoreException_runtimeExceptionSideEffectRetained() {
        // given
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable runnable = () -> {
            flag.set(true);
            throw new RuntimeException("boom");
        };
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        assertTrue(flag.get(), "Flag must stay true even though exception was thrown");
    }

    /**
     * Verifies that an {@link Error} (e.g., {@link AssertionError}) is also
     * caught and ignored.
     */
    @Test
    void safelyIgnoreException_errorIsIgnored() {
        // given
        Runnable runnable = () -> {
            throw new AssertionError("assert");
        };
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    /**
     * Confirms that a raw {@link Throwable} (neither {@link Exception} nor
     * {@link Error}) is swallowed.
     */
    @Test
    void safelyIgnoreException_customThrowableIsIgnored() throws Exception {
        // given
        Runnable runnable = () -> sneakyThrow(new Throwable("custom"));
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    /**
     * Checks that passing {@code null} as the {@link Runnable} does not
     * propagate a {@link NullPointerException} because the NPE occurs inside
     * the try‑block and is therefore caught.
     */
    @Test
    void safelyIgnoreException_nullRunnableIsSwallowed() {
        // given
        Runnable runnable = null;
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    /**
     * Validates that side‑effects performed before an exception are retained.
     */
    @Test
    void safelyIgnoreException_stateChangeBeforeException() {
        // given
        AtomicInteger counter = new AtomicInteger(0);
        Runnable runnable = () -> {
            // side‑effect
            counter.incrementAndGet();
            // then fail
            throw new IllegalStateException();
        };
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
        assertEquals(1, counter.get(), "Counter should have been incremented once");
    }

    /**
     * Ensures that multiple sequential calls behave correctly: the first call
     * swallows an exception, the second call runs without throwing.
     */
    @Test
    void safelyIgnoreException_multipleSequentialCalls() {
        // given
        AtomicBoolean flag = new AtomicBoolean(false);
        // First runnable throws, second runnable sets flag
        Runnable first = () -> {
            throw new RuntimeException("first");
        };
        Runnable second = () -> flag.set(true);
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(first));
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(second));
        assertTrue(flag.get(), "Flag must be true after the second successful call");
    }

    /**
     * Parameterized test that asserts no exception propagates for a variety of
     * {@link Throwable} implementations.
     */
    @ParameterizedTest(name = "{index} => throwable={0}")
    @MethodSource("throwableProvider")
    void safelyIgnoreException_variousThrowablesAreIgnored(Throwable toThrow) throws Exception {
        // given
        Runnable runnable = () -> sneakyThrow(toThrow);
        // when / then
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(runnable));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow0(Throwable t) throws T {
        // deliberately unchecked cast
        throw (T) t;
    }
}
