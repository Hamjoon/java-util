package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_getDeepestException_Test {

    /**
     * Custom RuntimeException used to verify that user‑defined subclasses are handled correctly.
     */
    private static final class MyRuntimeException extends RuntimeException {

        MyRuntimeException(String message) {
            super(message);
        }
    }

    /**
     * A Throwable whose {@code getCause()} method deliberately throws an {@link IllegalStateException}.
     *
     * This mimics a badly implemented exception type and is used to ensure that
     * {@link ExceptionUtilities#getDeepestException(Throwable)} does not swallow such errors.
     */
    private static final class ThrowingCauseException extends Exception {

        @Override
        public synchronized Throwable getCause() {
            throw new IllegalStateException("cause is broken");
        }
    }

    /**
     * Supplies a stream of arguments for {@link #shouldReturnDeepestCause}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for test naming),
     *   <li>the Throwable to pass to {@code getDeepestException},
     *   <li>the expected deepest Throwable.
     * </ul>
     */
    private static Stream<Arguments> provideDeepestExceptionCases() {
        // Simple case – no cause
        Exception noCause = new Exception("root");
        // Single level chain (Exception → IllegalArgumentException)
        Exception singleLevel = new Exception("level1", new IllegalArgumentException("deep"));
        // Multi‑level chain (RuntimeException → IOException → NullPointerException)
        RuntimeException multiLevel = new RuntimeException("top", new IOException("mid", new NullPointerException("bottom")));
        // Chain ending with an Error
        Exception errorChain = new Exception("level1", new Error("deepError"));
        // Five‑level mixed chain ending with a custom RuntimeException subclass
        MyRuntimeException customDeep = new MyRuntimeException("deep");
        Exception mixedChain = new Exception("e1", new IllegalArgumentException("e2", new IOException("e3", customDeep)));
        // RuntimeException with null message as deepest cause
        Exception nullMessageCause = new Exception("top", new RuntimeException((String) null));
        // Ten‑level deep chain, deepest message "deepest"
        Exception deepTen = new Exception("level0", new Exception("level1", new Exception("level2", new Exception("level3", new Exception("level4", new Exception("level5", new Exception("level6", new Exception("level7", new Exception("level8", new Exception("deepest"))))))))));
        return Stream.of(Arguments.of("No cause – returns same instance", noCause, noCause), Arguments.of("Single level – returns IllegalArgumentException", singleLevel, singleLevel.getCause()), Arguments.of("Multi level – returns NullPointerException", multiLevel, ((IOException) multiLevel.getCause()).getCause()), Arguments.of("Error as cause – returns Error instance", errorChain, errorChain.getCause()), Arguments.of("Mixed chain – returns custom MyRuntimeException", mixedChain, customDeep), Arguments.of("RuntimeException with null message – returns that instance", nullMessageCause, nullMessageCause.getCause()), Arguments.of("Ten‑level chain – returns deepest Exception with message 'deepest'", deepTen, deepTen.getCause().getCause().getCause().getCause().getCause().getCause().getCause().getCause().getCause()));
    }

    /**
     * Verify that when a Throwable has a chain of causes, the deepest (root) cause is returned.
     */
    @Test
    void shouldReturnDeepestCauseWhenMultipleCausesExist() {
        IllegalArgumentException leaf = new IllegalArgumentException("leaf message");
        Exception middle = new Exception("middle", leaf);
        Exception top = new Exception("top", middle);
        Throwable result = ExceptionUtilities.getDeepestException(top);
        // The result should be the leaf, not the original top exception
        assertNotSame(top, result, "Result should not be the original exception");
        assertSame(leaf, result, "Result should be the deepest cause");
        assertTrue(result.getMessage().contains("leaf message"));
    }

    /**
     * Verify that when a Throwable has no cause, the same instance is returned.
     */
    @Test
    void shouldReturnSameInstanceWhenNoCause() {
        NullPointerException single = new NullPointerException("single");
        Throwable result = ExceptionUtilities.getDeepestException(single);
        assertSame(single, result, "When there is no cause, the original throwable should be returned");
    }

    /**
     * Verify that passing {@code null} results in a {@link NullPointerException}.
     * The method does not guard against null, so the expected behaviour is an NPE.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> ExceptionUtilities.getDeepestException(null), "Method should propagate NPE when supplied argument is null");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal (non‑exception‑throwing) cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideDeepestExceptionCases")
    @DisplayName("Should return the deepest cause for various throwable chains")
    void shouldReturnDeepestCause(String description, Throwable input, Throwable expected) {
        // Act
        Throwable result = ExceptionUtilities.getDeepestException(input);
        // Assert – the result must be the exact expected instance
        assertSame(expected, result, () -> "Expected deepest cause to be [" + expected + "] but got [" + result + "]");
    }

    @Test
    @DisplayName("When getCause() itself throws, the exception propagates")
    void shouldPropagateExceptionFromGetCause() {
        ThrowingCauseException throwing = new ThrowingCauseException();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ExceptionUtilities.getDeepestException(throwing), "Expected the IllegalStateException from overridden getCause() to propagate");
        assertEquals("cause is broken", ex.getMessage());
    }
}
