package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ExceptionUtilities_safelyIgnoreException_3_Test {

    /**
     * Helper subclasses used only for the test suite.
     */
    static class CustomOutOfMemoryError extends OutOfMemoryError {

        CustomOutOfMemoryError(String message) {
            super(message);
        }
    }

    static class CustomCheckedException extends Exception {

        CustomCheckedException(String message) {
            super(message);
        }
    }

    /**
     * All throwables that must be **ignored** (i.e. no exception should be propagated).
     */
    static Stream<Arguments> ignoredThrowablesProvider() {
        return Stream.of(// null reference
        Arguments.of(null, "null reference"), // regular exception
        Arguments.of(new RuntimeException("test"), "RuntimeException"), // generic java.lang.Error (not OutOfMemoryError)
        Arguments.of(new Error("generic error"), "Error"), // StackOverflowError (another Error subtype)
        Arguments.of(new StackOverflowError("SO"), "StackOverflowError"), // checked IOException
        Arguments.of(new IOException("IO failure"), "IOException"), // user‑defined checked exception
        Arguments.of(new CustomCheckedException("custom checked"), "CustomCheckedException"), // plain java.lang.Throwable
        Arguments.of(new Throwable("plain throwable"), "Throwable"), // generic Exception (checked)
        Arguments.of(new Exception("generic exception"), "Exception"));
    }

    /**
     * All throwables that must be **re‑thrown** as an {@link OutOfMemoryError}.
     */
    static Stream<Arguments> rethrownThrowablesProvider() {
        return Stream.of(// direct OutOfMemoryError with message
        Arguments.of(new OutOfMemoryError("OOM"), "OutOfMemoryError with message"), // subclass of OutOfMemoryError
        Arguments.of(new CustomOutOfMemoryError("custom OOM"), "CustomOutOfMemoryError"), // OutOfMemoryError with null message
        Arguments.of(new OutOfMemoryError(), "OutOfMemoryError with null message"));
    }

    @Test
    @DisplayName("safelyIgnoreException should re‑throw OutOfMemoryError")
    void testOutOfMemoryErrorIsRethrown() {
        // given
        OutOfMemoryError error = new OutOfMemoryError("simulated OOM");
        // when / then
        assertThatExceptionOfType(OutOfMemoryError.class).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(error)).withMessageContaining("simulated OOM");
    }

    @Test
    @DisplayName("safelyIgnoreException should ignore non‑OutOfMemoryError throwables")
    void testNonOutOfMemoryErrorIsIgnored() {
        // given
        IllegalArgumentException illegalArg = new IllegalArgumentException("bad argument");
        // when / then
        assertThatNoException().isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(illegalArg));
    }

    @Test
    @DisplayName("safelyIgnoreException should safely ignore a null throwable")
    void testNullThrowableIsIgnored() {
        // given
        Throwable nullThrowable = null;
        // when / then
        assertThatNoException().isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(nullThrowable));
    }

    @ParameterizedTest(name = "[{index}] Ignored throwable: {1}")
    @MethodSource("ignoredThrowablesProvider")
    @DisplayName("safelyIgnoreException should ignore non‑OutOfMemoryError throwables (parameterised)")
    void testIgnoredThrowables(Throwable t, String description) {
        // when / then
        assertThatNoException().as("Throwable %s should be ignored", description).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(t));
    }

    @ParameterizedTest(name = "[{index}] Rethrown throwable: {1}")
    @MethodSource("rethrownThrowablesProvider")
    @DisplayName("safelyIgnoreException should re‑throw OutOfMemoryError and its subclasses")
    void testRethrownOutOfMemoryErrors(Throwable t, String description) {
        // when / then
        assertThatExceptionOfType(OutOfMemoryError.class).as("Throwable %s should be re‑thrown as OutOfMemoryError", description).isThrownBy(() -> ExceptionUtilities.safelyIgnoreException(t));
    }

    @Test
    @DisplayName("safelyIgnoreException should re‑throw the exact OutOfMemoryError instance passed")
    void testOutOfMemoryErrorIdentityPreserved() {
        // given – keep a reference to the instance
        OutOfMemoryError outOfMemoryInstance = new OutOfMemoryError("same instance");
        // when
        Throwable caught = catchThrowable(() -> ExceptionUtilities.safelyIgnoreException(outOfMemoryInstance));
        // then – the thrown throwable must be the **same** object (identity)
        assertThat(caught).as("The method must re‑throw the exact instance it received").isSameAs(outOfMemoryInstance);
    }
}
