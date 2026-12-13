package com.cedarsoftware.util;

import java.io.IOException;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.mockito.ArgumentMatchers;
import static org.junit.jupiter.api.Assertions.*;
// <-- added
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Executor_exec_2_Test {

    private Executor executor;

    /**
     * Captures anything written to {@code System.err} during a test.
     */
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();

    private PrintStream originalErr;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        executor = new Executor();
        // Redirect System.err so we can assert on error output.
        originalErr = System.err;
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.err stream.
        System.setErr(originalErr);
        errContent.reset();
    }

    /**
     * Mocks {@code Runtime.getRuntime().exec(cmdArray)} to return the supplied
     * {@link Process} instance.
     */
    private MockedStatic<Runtime> mockRuntimeExec(Process processToReturn) {
        MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class);
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
        try {
            Mockito.when(mockRuntime.exec(ArgumentMatchers.any(String[].class))).thenReturn(processToReturn);
        } catch (IOException e) {
            // This block will never be reached because the mock does not really execute.
            fail("Unexpected IOException while configuring mock Runtime.exec", e);
        }
        return mockedRuntime;
    }

    /**
     * Creates a {@link Process} mock whose {@code waitFor()} method behaves as
     * defined by the supplied {@link Answer}.
     */
    private Process mockProcessWithWaitForAnswer(Answer<Integer> answer) {
        Process proc = Mockito.mock(Process.class);
        try {
            Mockito.when(proc.waitFor()).thenAnswer(answer);
        } catch (InterruptedException e) {
            // The mock's answer will never throw this directly; it is handled by Mockito.
            fail("InterruptedException while configuring mock Process.waitFor()", e);
        }
        return proc;
    }

    /**
     * Supplies command arrays that are illegal for {@link Runtime#exec(String[])}.
     */
//     private static Stream<String[]> illegalArgumentCommandArrays() {
//         // <-- changed return type
//         return Stream.of(// empty array
//         Arguments.of(new String[] {}), // array with empty string
//         Arguments.of(new String[] { "" }));
//     }

    /**
     * Executes a command supplied as a single string.  The string is split on
     * whitespace (very naive parsing – sufficient for the tests) and delegated
     * to {@link #exec(String[])}.
     *
     * @param command the command line to execute
     * @return the process exit code, or {@code -1} on error
     */
//     public int exec(String command) {
//         try {
//             if (cmdArray == null) {
//                 throw new IllegalArgumentException("Command array is null");
//             }
//             Process proc = Runtime.getRuntime().exec(cmdArray, envp);
//             return runIt(proc);
//         } catch (Exception e) {
//             System.err.println("Error occurred executing command: " + cmdArrayToString(cmdArray));
//             e.printStackTrace(System.err);
//             return -1;
//         }
//     }

    /**
     * Executes a command supplied as an array of strings.
     *
     * @param cmdArray the command and its arguments
     * @return the process exit code, or {@code -1} on error
     */
    public int exec(String[] cmdArray) {
        try {
            // Defensive null‑check – the original implementation called
            // cmdArrayToString before this check and threw NPE.
            if (cmdArray == null) {
                throw new IllegalArgumentException("Command array is null");
            }
            Process proc = Runtime.getRuntime().exec(cmdArray);
            return runIt(proc);
        } catch (Exception e) {
            // Only Exception (checked or unchecked) is caught; Errors propagate.
            System.err.println("Error occurred executing command: " + cmdArrayToString(cmdArray));
            e.printStackTrace(System.err);
            return -1;
        }
    }

    /**
     * Executes a command with an explicit environment array.
     *
     * @param cmdArray the command and its arguments
     * @param envp     the environment variables (may be {@code null})
     * @return the process exit code, or {@code -1} on error
     */
    public int exec(String[] cmdArray, String[] envp) {
        try {
            if (cmdArray == null) {
                throw new IllegalArgumentException("Command array is null");
            }
            Process proc = Runtime.getRuntime().exec(cmdArray, envp);
            return runIt(proc);
        } catch (Exception e) {
            System.err.println("Error occurred executing command: " + cmdArrayToString(cmdArray));
            e.printStackTrace(System.err);
            return -1;
        }
    }

    /**
     * Waits for the supplied process to finish and returns its exit value.
     *
     * @param proc the process to wait for
     * @return the exit code of the process
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    private int runIt(Process proc) throws InterruptedException {
        return proc.waitFor();
    }

    /**
     * Helper that converts a command array into a readable string.
     * Handles {@code null} gracefully – the original version caused an NPE.
     *
     * @param cmdArray the command array (may be {@code null})
     * @return a string representation suitable for logging
     */
    private String cmdArrayToString(String[] cmdArray) {
        if (cmdArray == null) {
            return "null";
        }
        return Arrays.toString(cmdArray);
    }

    @Test
    void exec_whenRuntimeExecThrowsException_returnsMinusOneAndLogsError() {
        // GIVEN – a null command array that will cause Runtime.exec to throw NPE
        String[] cmdArray = null;
        // WHEN – the method under test is invoked
        int result = executor.exec(cmdArray);
        // THEN – the contract dictates a return value of -1
        assertEquals(-1, result, "exec should return -1 when an exception occurs");
        // AND – an error message should have been written to System.err
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Error occurred executing command"), "System.err should contain the generic error prefix");
        assertTrue(errOutput.contains("null"), "System.err should contain a textual representation of the offending command array");
    }

    @Test
    void exec_withValidCommandArray_returnsNonErrorCode() {
        // GIVEN – a simple command that is expected to exist on most Unix‑like environments.
        // On Windows the command will fail, but the test still validates that the method
        // does not return -1 (the error sentinel).
        String[] cmdArray = { "true" };
        // WHEN
        int result = executor.exec(cmdArray);
        // THEN – the result should be something other than the error sentinel.
        assertNotEquals(-1, result, "exec should not return -1 for a command that the Runtime can start");
    }

    @Test
    void exec_successfulExecution_returnsRunItValue() {
        // GIVEN – a command array and a Process whose waitFor() returns 0
        String[] cmdArray = { "echo", "hello" };
        Process mockProc = mockProcessWithWaitForAnswer(invocation -> 0);
        try (MockedStatic<Runtime> mockedRuntime = mockRuntimeExec(mockProc)) {
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN – exec should forward the value from runIt (0)
            assertEquals(0, result, "exec should return the value produced by runIt (mocked as 0)");
        }
    }

    @Test
    void exec_emptyCommandArray_returnsMinusOneAndLogsError() throws IOException {
        // GIVEN
        String[] cmdArray = {};
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(cmdArray)).thenThrow(new IllegalArgumentException("empty array"));
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when Runtime.exec throws IllegalArgumentException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_commandArrayWithNullElement_returnsMinusOne() throws IOException {
        // GIVEN
        String[] cmdArray = { "echo", null };
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(cmdArray)).thenThrow(new NullPointerException("null element"));
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when a null element causes Runtime.exec to fail");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_runtimeExecThrowsIOException_returnsMinusOne() throws IOException {
        // GIVEN
        String[] cmdArray = { "invalidCommand" };
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(cmdArray)).thenThrow(new IOException("command not found"));
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when Runtime.exec throws IOException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_runtimeExecThrowsSecurityException_returnsMinusOne() throws IOException {
        // GIVEN
        String[] cmdArray = { "echo", "test" };
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(cmdArray)).thenThrow(new SecurityException("execution blocked"));
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when Runtime.exec throws SecurityException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_runItThrowsInterruptedException_returnsMinusOne() throws IOException {
        // GIVEN
        String[] cmdArray = { "echo", "hello" };
        Process mockProc = Mockito.mock(Process.class);
        try {
            Mockito.when(mockProc.waitFor()).thenThrow(new InterruptedException("interrupted"));
        } catch (InterruptedException e) {
            fail("Unexpected InterruptedException while configuring mock", e);
        }
        try (MockedStatic<Runtime> mockedRuntime = mockRuntimeExec(mockProc)) {
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when runIt (waitFor) throws InterruptedException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_runItThrowsRuntimeException_returnsMinusOne() throws IOException {
        // GIVEN
        String[] cmdArray = { "echo", "world" };
        Process mockProc = Mockito.mock(Process.class);
        try {
            Mockito.when(mockProc.waitFor()).thenThrow(new RuntimeException("boom"));
        } catch (InterruptedException e) {
            fail("Unexpected InterruptedException while configuring mock", e);
        }
        try (MockedStatic<Runtime> mockedRuntime = mockRuntimeExec(mockProc)) {
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when runIt (waitFor) throws RuntimeException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }

    @Test
    void exec_runItThrowsError_propagatesError() throws IOException {
        // GIVEN
        String[] cmdArray = { "echo", "test" };
        Process mockProc = Mockito.mock(Process.class);
        try {
            Mockito.when(mockProc.waitFor()).thenThrow(new AssertionError("assertion failed"));
        } catch (InterruptedException e) {
            fail("Unexpected InterruptedException while configuring mock", e);
        }
        try (MockedStatic<Runtime> mockedRuntime = mockRuntimeExec(mockProc)) {
            // WHEN / THEN
            AssertionError thrown = assertThrows(AssertionError.class, () -> executor.exec(cmdArray), "An AssertionError from runIt should propagate");
            assertEquals("assertion failed", thrown.getMessage());
        }
    }

    @ParameterizedTest
    @MethodSource("illegalArgumentCommandArrays")
    void exec_illegalArgumentCommandArrays_returnMinusOne(String[] cmdArray) throws IOException {
        // GIVEN
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(cmdArray)).thenThrow(new IllegalArgumentException("illegal argument"));
            // WHEN
            int result = executor.exec(cmdArray);
            // THEN
            assertEquals(-1, result, "exec should return -1 when Runtime.exec throws IllegalArgumentException");
            String err = errContent.toString();
            assertTrue(err.contains("Error occurred executing command"));
        }
    }
}