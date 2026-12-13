package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Executor_exec_3_Test {

    private Executor executor;

    /* -------------------------------------------------------------
     *  Helper class for parameterized normal‑flow tests
     * ------------------------------------------------------------- */
    private static class NormalCase {

        final String command;

        final String[] envp;

        final int expectedExitCode;

        final String description;

        NormalCase(String command, String[] envp, int expectedExitCode, String description) {
            this.command = command;
            this.envp = envp;
            this.expectedExitCode = expectedExitCode;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /* -------------------------------------------------------------
     *  Normal flow – successful execution (parameterized)
     * ------------------------------------------------------------- */
    private static Stream<NormalCase> normalCasesProvider() {
        return Stream.of(// Valid command with non‑null env array
        new NormalCase("echo Hello", new String[] { "PATH=/usr/bin", "LANG=en_US.UTF-8" }, 0, "Valid command string and a non‑null environment array."), // Valid command with null env array
        new NormalCase("date", null, 0, "Valid command with a null environment array."), // Empty command string with empty env array
        new NormalCase("", new String[] {}, 0, "Empty command string (treated as a valid command by the mocked Runtime)."));
    }

    /**
     * Verify that {@link Executor#exec(String, String[])} returns the value produced by the
     * private {@code runIt} method when the underlying {@link Process} finishes normally.
     */
    @Test
    void exec_returnsProcessResult_whenProcessExecutesSuccessfully() throws IOException, InterruptedException {
        // GIVEN
        String command = "dummyCommand";
        String[] env = new String[] { "VAR=VALUE" };
        // Mock Process to behave like a successfully finished process
        Process mockProcess = mock(Process.class);
        // simulate exit code 0
        when(mockProcess.waitFor()).thenReturn(0);
        when(mockProcess.exitValue()).thenReturn(0);
        // Provide empty streams so that any reading in runIt does not block
        InputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        when(mockProcess.getInputStream()).thenReturn(emptyIn);
        when(mockProcess.getErrorStream()).thenReturn(emptyIn);
        // Mock the static Runtime.getRuntime().exec(...) call
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenReturn(mockProcess);
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(0, result, "Executor should return the exit code of the mocked process");
        }
    }

    /**
     * Verify that {@link Executor#exec(String, String[])} returns {@code -1}
     * when {@link Runtime#exec(String, String[])} throws an exception.
     */
    @Test
    void exec_returnsMinusOne_whenRuntimeExecThrowsException() throws IOException {
        // GIVEN
        String command = "badCommand";
        String[] env = null;
        // Mock the static Runtime.getRuntime().exec(...) to throw an IOException
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenThrow(new IOException("simulated failure"));
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when an exception occurs during exec");
        }
    }

    /* -------------------------------------------------------------
     *  Boundary – very large envp array
     * ------------------------------------------------------------- */
    @Test
    void exec_handlesVeryLargeEnvArray_successfully() throws IOException, InterruptedException {
        // GIVEN
        String command = "echo Test";
        // Build an env array with 100 entries (VAR0=0 ... VAR99=99)
        String[] largeEnv = new String[100];
        for (int i = 0; i < 100; i++) {
            largeEnv[i] = "VAR" + i + "=" + i;
        }
        Process mockProcess = mock(Process.class);
        when(mockProcess.waitFor()).thenReturn(0);
        when(mockProcess.exitValue()).thenReturn(0);
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        when(mockProcess.getInputStream()).thenReturn(empty);
        when(mockProcess.getErrorStream()).thenReturn(empty);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, largeEnv)).thenReturn(mockProcess);
            // WHEN
            int result = executor.exec(command, largeEnv);
            // THEN
            assertEquals(0, result, "Executor should correctly handle a large envp array and return 0.");
        }
    }

    /* -------------------------------------------------------------
     *  Exception – null command
     * ------------------------------------------------------------- */
    @Test
    void exec_returnsMinusOne_whenCommandIsNull() throws IOException {
        // GIVEN
        String command = null;
        String[] env = null;
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenThrow(new NullPointerException("command is null"));
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws NullPointerException due to null command.");
        }
    }

    /* -------------------------------------------------------------
     *  Exception – command not found (IOException)
     * ------------------------------------------------------------- */
    @Test
    void exec_returnsMinusOne_whenCommandNotFound() throws IOException {
        // GIVEN
        String command = "nonexistent_command_12345";
        String[] env = null;
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenThrow(new IOException("command not found"));
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IOException because command cannot be located.");
        }
    }

    /* -------------------------------------------------------------
     *  Exception – security manager denies execution
     * ------------------------------------------------------------- */
    @Test
    void exec_returnsMinusOne_whenSecurityExceptionThrown() throws IOException {
        // GIVEN
        String command = "echo Secure";
        String[] env = null;
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenThrow(new SecurityException("execution denied"));
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when a SecurityException is thrown by Runtime.exec.");
        }
    }

    /* -------------------------------------------------------------
     *  Exception – envp contains null element
     * ------------------------------------------------------------- */
    @Test
    void exec_returnsMinusOne_whenEnvContainsNullElement() throws IOException {
        // GIVEN
        String command = "echo Test";
        String[] env = new String[] { "PATH=/usr/bin", null, "HOME=/home/user" };
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenThrow(new NullPointerException("env element null"));
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws NullPointerException because envp contains a null element.");
        }
    }

    /* -------------------------------------------------------------
     *  Exception – runIt interrupted (InterruptedException)
     * ------------------------------------------------------------- */
    @Test
    void exec_returnsMinusOne_whenRunItInterrupted() throws IOException, InterruptedException {
        // GIVEN
        String command = "echo Interrupted";
        String[] env = null;
        Process mockProcess = mock(Process.class);
        // Simulate waitFor throwing InterruptedException
        when(mockProcess.waitFor()).thenThrow(new InterruptedException("interrupted"));
        // Streams are still needed to avoid NPE inside runIt (if it reads them)
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        when(mockProcess.getInputStream()).thenReturn(empty);
        when(mockProcess.getErrorStream()).thenReturn(empty);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            when(mockRuntime.exec(command, env)).thenReturn(mockProcess);
            // WHEN
            int result = executor.exec(command, env);
            // THEN
            assertEquals(-1, result, "Executor should return -1 when runIt (via Process.waitFor) throws InterruptedException.");
        }
    }
}
