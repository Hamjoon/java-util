package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Executor_getError_Test {

    /**
     * Supplies non‑null values (including empty string) for the parameterized test above.
     */
    private static Stream<Arguments> provideNonNullErrorValues() {
        return Stream.of(Arguments.of("File not found"), // empty string case
        Arguments.of(""));
    }

    /**
     * Utility method that uses reflection to set the private {@code _error} field of {@link Executor}.
     *
     * @param executor the instance whose field should be modified
     * @param value    the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateErrorField(Executor executor, String value) throws Exception {
        Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        errorField.set(executor, value);
    }

    /**
     * Verify that a newly created {@link Executor} returns {@code null}
     * for {@code getError()} before any command is executed.
     */
    @Test
    void getError_ReturnsNull_OnNewInstance() {
        Executor executor = new Executor();
        assertNull(executor.getError(), "Expected error to be null before any exec call");
    }

    /**
     * Verify that {@code getError()} returns a non‑null value after an
     * execution that fails. The command {@code "nonexistent_command_xyz"} is
     * highly unlikely to exist on any platform, causing the underlying
     * exec to fail and the {@code Executor} to populate its error field.
     */
    @Test
    void getError_ReturnsNonNull_AfterFailedExec() {
        Executor executor = new Executor();
        // Use a command that should not exist on any OS.
        // The exec method returns an int status code; we ignore it here.
        executor.exec("nonexistent_command_xyz");
        // After a failed execution the error message should be set.
        String error = executor.getError();
        assertNotNull(error, "Expected error to be non‑null after a failed exec");
        // The error message should contain some indication of failure.
        assertTrue(error.toLowerCase().contains("not found") || error.toLowerCase().contains("error") || error.toLowerCase().contains("cannot"), "Error message should contain a hint of the failure");
    }

    /**
     * Parameterized test that sets the private {@code _error} field via reflection
     * and verifies that {@code getError()} returns exactly the same value.
     *
     * @param errorValue the value to inject into the private field
     */
    @ParameterizedTest(name = "[{index}] set _error = \"{0}\"")
    @MethodSource("provideNonNullErrorValues")
    void getError_ReturnsValueSetViaReflection(String errorValue) throws Exception {
        Executor executor = new Executor();
        setPrivateErrorField(executor, errorValue);
        assertEquals(errorValue, executor.getError(), "Getter should return the exact value that was set via reflection");
    }

    /**
     * Verify that assigning {@code null} to the private {@code _error} field via reflection
     * results in {@code getError()} returning {@code null}.
     */
    @Test
    void getError_ReturnsNull_AfterReflectionAssignNull() throws Exception {
        Executor executor = new Executor();
        setPrivateErrorField(executor, null);
        assertNull(executor.getError(), "Getter should return null when the private field is set to null");
    }

    /**
     * Simulate a failed execution by directly injecting an error message into the private field.
     * This demonstrates that {@code getError()} simply returns whatever string the executor records.
     */
    @Test
    void getError_ReturnsInjectedError_AfterExecFailureSimulation() throws Exception {
        Executor executor = new Executor();
        String simulatedError = "Execution failed: permission denied";
        setPrivateErrorField(executor, simulatedError);
        assertEquals(simulatedError, executor.getError(), "Getter should return the simulated error message");
    }

    /**
     * After setting the error once via reflection, multiple calls to {@code getError()}
     * must consistently return the same value.
     */
    @Test
    void getError_ConsistentAcrossMultipleCalls() throws Exception {
        Executor executor = new Executor();
        String errorMessage = "Transient error";
        setPrivateErrorField(executor, errorMessage);
        // Call getter multiple times and verify each result is identical
        assertAll("Repeated getError() calls", () -> assertEquals(errorMessage, executor.getError(), "First call should return the injected error"), () -> assertEquals(errorMessage, executor.getError(), "Second call should return the same error"), () -> assertEquals(errorMessage, executor.getError(), "Third call should still return the same error"));
    }
}
