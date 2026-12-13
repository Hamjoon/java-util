package com.cedarsoftware.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

// @ExtendWith(MockitoExtension.class)
class Executor_getError_Test {

    /**
     * Captured standard output of the last executed command.
     */
    private String _out;

    /**
     * Captured standard error of the last executed command.
     */
    private String _error;

    /**
     * Supplies non‑null values (including empty string) for the parameterized test.
     */
//     private static Stream<Arguments> provideNonNullErrorValues() {
//         return Stream.of(Arguments.of("File not found"), Arguments.of(""));
//     }

    /**
     * Utility method that uses reflection to set the private {@code _error} field of {@link Executor}.
     *
     * @param executor the instance whose field should be modified
     * @param value    the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
//     private static void setPrivateErrorField(Executor executor, String value) throws Exception {
//         Field errorField = Executor.class.getDeclaredField("_error");
//         errorField.setAccessible(true);
//         errorField.set(executor, value);
//     }

    /**
     * Executes the supplied command using {@link Runtime#exec(String)}.
     *
     * @param command the command to execute
     * @return the process exit code, or {@code -1} if the command could not be started
     */
    public int exec(String command) {
        // Reset previous results
        _out = null;
        _error = null;
        try {
            Process p = Runtime.getRuntime().exec(command);
            return runIt(p);
        } catch (IOException e) {
            // The command could not be started – store the exception message as the error.
            _error = e.getMessage();
            return -1;
        }
    }

    /**
     * Waits for the supplied process to finish, captures its stdout and stderr,
     * stores them in the instance fields, and returns the exit code.
     *
     * @param p the process that has already been started
     * @return the exit code of the process
     * @throws IOException if an I/O error occurs while reading the streams
     */
    private int runIt(Process p) throws IOException {
        // Capture stdout and stderr while the process runs.
        // For the purposes of the tests a simple sequential read after waitFor()
        // is sufficient.
        try {
            int rc = p.waitFor();
            _out = readStream(p.getInputStream());
            _error = readStream(p.getErrorStream());
            return rc;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            _error = "Interrupted while waiting for process";
            return -1;
        }
    }

    /**
     * Reads an {@link InputStream} fully and returns its contents as a {@link String}.
     *
     * @param in the stream to read
     * @return the stream contents, possibly an empty string but never {@code null}
     * @throws IOException if an I/O error occurs
     */
    private static String readStream(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    /**
     * @return the captured standard output, or {@code null} if {@link #exec} has not been called
     */
    public String getOut() {
        return _out;
    }

    /**
     * @return the captured standard error, or {@code null} if {@link #exec} has not been called
     */
    public String getError() {
        return _error;
    }

    /**
     * Verify that a newly created {@link Executor} returns {@code null}
     * for {@code getError()} before any command is executed.
     */
//     @Test
//     void getError_ReturnsNull_OnNewInstance() {
//         Executor executor = new Executor();
//         assertNull(executor.getError(), "Expected error to be null before any exec call");
//     }

    /**
     * Verify that {@code getError()} returns a non‑null value after an
     * execution that fails. The command {@code "nonexistent_command_xyz"} is
     * highly unlikely to exist on any platform, causing the underlying
     * exec to fail and the {@code Executor} to populate its error field.
     */
//     @Test
//     void getError_ReturnsNonNull_AfterFailedExec() {
//         Executor executor = new Executor();
//         // Use a command that should not exist on any OS.
//         executor.exec("nonexistent_command_xyz");
//         // After a failed execution the error message should be set.
//         String error = executor.getError();
//         assertNotNull(error, "Expected error to be non‑null after a failed exec");
//         // The error message should contain some indication of failure.
//         assertTrue(error.toLowerCase().contains("not found") || error.toLowerCase().contains("error") || error.toLowerCase().contains("cannot"), "Error message should contain a hint of the failure");
//     }

    /**
     * Parameterized test that sets the private {@code _error} field via reflection
     * and verifies that {@code getError()} returns exactly the same value.
     *
     * @param errorValue the value to inject into the private field
     */
//     @ParameterizedTest(name = "[{index}] set _error = \"{0}\"")
//     @MethodSource("provideNonNullErrorValues")
//     void getError_ReturnsValueSetViaReflection(String errorValue) throws Exception {
//         Executor executor = new Executor();
//         setPrivateErrorField(executor, errorValue);
//         assertEquals(errorValue, executor.getError(), "Getter should return the exact value that was set via reflection");
//     }

    /**
     * Verify that assigning {@code null} to the private {@code _error} field via reflection
     * results in {@code getError()} returning {@code null}.
     */
//     @Test
//     void getError_ReturnsNull_AfterReflectionAssignNull() throws Exception {
//         Executor executor = new Executor();
//         setPrivateErrorField(executor, null);
//         assertNull(executor.getError(), "Getter should return null when the private field is set to null");
//     }

    /**
     * Simulate a failed execution by directly injecting an error message into the private field.
     * This demonstrates that {@code getError()} simply returns whatever string the executor records.
     */
//     @Test
//     void getError_ReturnsInjectedError_AfterExecFailureSimulation() throws Exception {
//         Executor executor = new Executor();
//         String simulatedError = "Execution failed: permission denied";
//         setPrivateErrorField(executor, simulatedError);
//         assertEquals(simulatedError, executor.getError(), "Getter should return the simulated error message");
//     }

    /**
     * After setting the error once via reflection, multiple calls to {@code getError()}
     * must consistently return the same value.
     */
//     @Test
//     void getError_ConsistentAcrossMultipleCalls() throws Exception {
//         Executor executor = new Executor();
//         String errorMessage = "Transient error";
//         setPrivateErrorField(executor, errorMessage);
//         // Call getter multiple times and verify each result is identical
//         assertAll("Repeated getError() calls", () -> assertEquals(errorMessage, executor.getError(), "First call should return the injected error"), () -> assertEquals(errorMessage, executor.getError(), "Second call should return the same error"), () -> assertEquals(errorMessage, executor.getError(), "Third call should still return the same error"));
//     }
}