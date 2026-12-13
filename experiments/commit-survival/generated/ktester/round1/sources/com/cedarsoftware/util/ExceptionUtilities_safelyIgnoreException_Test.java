package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_Test {

    /**
     * Custom subclass of {@link OutOfMemoryError} used to verify that
     * subclasses are also re‑thrown unchanged.
     */
    private static final class MyOutOfMemoryError extends OutOfMemoryError {

        MyOutOfMemoryError(String message) {
            super(message);
        }
    }

    /**
     * All throwables that should cause the method to re‑throw.
     *
     * @return a stream of arguments: the throwable instance and a description.
     */
    private static Stream<Arguments> rethrowableProvider() {
        return Stream.of(Arguments.of(new OutOfMemoryError("OOM simulated"), "OutOfMemoryError should be re‑thrown"), Arguments.of(new MyOutOfMemoryError("custom OOM subclass"), "Subclass of OutOfMemoryError should be re‑thrown"));
    }

    /**
     * All throwables that should be ignored (i.e., no exception is thrown).
     *
     * @return a stream of arguments: the throwable instance (or null) and a description.
     */
    private static Stream<Arguments> ignoredProvider() {
        return Stream.of(Arguments.of(new IllegalArgumentException("invalid argument"), "IllegalArgumentException must be ignored"), Arguments.of(new Error("generic error"), "Error that is not OutOfMemoryError must be ignored"), Arguments.of(null, "null must be ignored"), Arguments.of(new java.io.IOException("IO simulated"), "IOException must be ignored"), Arguments.of(new Throwable("plain throwable"), "Raw Throwable must be ignored"), Arguments.of(new AssertionError("assertion failed"), "AssertionError (non‑OOM Error) must be ignored"));
    }

    /**
     * Verify that an {@link OutOfMemoryError} is *re‑thrown* by the method.
     */
    @Test
    void safelyIgnoreException_rethrowsOutOfMemoryError() {
        OutOfMemoryError oome = new OutOfMemoryError("simulated OOM");
        OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, () -> ExceptionUtilities.safelyIgnoreException(oome));
        // The same instance should be propagated.
        assertSame(oome, thrown, "The original OutOfMemoryError must be re‑thrown unchanged");
    }

    /**
     * Verify that a regular {@link Exception} (or any non‑OOM {@link Throwable})
     * is silently ignored – the method returns normally without throwing.
     */
    @Test
    void safelyIgnoreException_ignoresNonOutOfMemoryError() {
        Exception generic = new Exception("generic exception");
        // The call should complete without any exception.
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(generic));
    }

    /**
     * Verify that passing {@code null} does not cause a {@link NullPointerException}
     * because {@code instanceof} safely handles null.
     */
    @Test
    void safelyIgnoreException_handlesNullGracefully() {
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(null));
    }

    /**
     * Verify that {@link OutOfMemoryError} and any subclass are re‑thrown.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("rethrowableProvider")
    @DisplayName("safelyIgnoreException re‑throws OutOfMemoryError and its subclasses")
    void safelyIgnoreException_rethrowsOutOfMemoryErrorVariants(Throwable t, String description) {
        // The exact same instance must be propagated.
        Throwable thrown = assertThrows(t.getClass(), () -> ExceptionUtilities.safelyIgnoreException(t));
        assertSame(t, thrown, "Method must re‑throw the original throwable unchanged");
    }

    /**
     * Verify that every non‑OutOfMemoryError throwable is silently ignored.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("ignoredProvider")
    @DisplayName("safelyIgnoreException ignores non‑OutOfMemoryError throwables")
    void safelyIgnoreException_ignoresAllOtherThrowables(Throwable t, String description) {
        assertDoesNotThrow(() -> ExceptionUtilities.safelyIgnoreException(t), () -> "Method should not throw for: " + description);
    }
}
