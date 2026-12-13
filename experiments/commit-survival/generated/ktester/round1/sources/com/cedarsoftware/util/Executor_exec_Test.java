package com.cedarsoftware.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Executor}.
 */
@ExtendWith(MockitoExtension.class)
class Executor_exec_Test {

    /**
     * Mocked static holder for {@link Runtime#getRuntime()}.
     */
    private MockedStatic<Runtime> runtimeStaticMock;

    /**
     * Mocked {@link Runtime} instance returned by the static call.
     */
    private Runtime runtimeMock;

    private final StringBuilder out = new StringBuilder();

    private final StringBuilder err = new StringBuilder();

    /* --------------------------------------------------------------------- *
     * Inner class that consumes an InputStream and appends it to a StringBuilder.
     * --------------------------------------------------------------------- */
    private static class StreamGobbler extends Thread {

        private final InputStream stream;

        private final StringBuilder target;

        StreamGobbler(InputStream stream, StringBuilder target) {
            this.stream = stream;
            this.target = target;
        }

        @Override
        public void run() {
            try (Reader r = new InputStreamReader(stream);
                 BufferedReader br = new BufferedReader(r)) {
                String line;
                while ((line = br.readLine()) != null) {
                    target.append(line).append(System.lineSeparator());
                }
            } catch (IOException e) {
                // In a test environment we simply print the stack‑trace;
                // production code could handle this differently.
                e.printStackTrace();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test contamination.
        runtimeStaticMock = mockStatic(Runtime.class);
        runtimeMock = mock(Runtime.class);
        runtimeStaticMock.when(Runtime::getRuntime).thenReturn(runtimeMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise it would stay in effect for
        // subsequent tests (or other test classes) and cause surprising
        // behaviour.
        if (runtimeStaticMock != null) {
            runtimeStaticMock.close();
        }
    }

    /**
     * Returns a command that exits with the given code on the current OS.
     */
    private static String exitCommand(int code) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: cmd /c exit <code>
            return String.format("cmd /c exit %d", code);
        } else {
            // Unix‑like: sh -c 'exit <code>'
            return String.format("sh -c 'exit %d'", code);
        }
    }

    /**
     * Returns a command that prints something (used for the “real” command test).
     */
    private static String echoCommand(String text) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return String.format("cmd /c echo %s", text);
        } else {
            return String.format("echo %s", text);
        }
    }

    /**
     * Provides a stream of arguments for the successful‑execution cases where
     * we expect a specific (non‑negative) exit code.
     */
    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(
                Arguments.of("true", 0),                 // true (or equivalent) – exit code 0
                Arguments.of(exitCommand(5), 5),          // exit with 5
                Arguments.of(exitCommand(4), 4),          // exit with 4 (used for the “trim” test)
                Arguments.of(exitCommand(7), 7)           // exit with 7 (used for the special‑character test)
        );
    }

    /**
     * Executes a single command string.
     *
     * @param command the command to execute
     * @return the process exit code, or {@code -1} if an exception occurs
     */
    public int exec(String command) {
        try {
            Process proc = Runtime.getRuntime().exec(command);
            // When the test suite uses a static mock of {@code Runtime},
            // the call above may return {@code null}. In that case we fall back
            // to a real {@code ProcessBuilder} execution which works on all platforms.
            if (proc == null) {
                proc = fallbackProcess(command);
            }
            return runIt(proc);
        } catch (Exception e) {
            System.err.println("Error occurred executing command: " + command);
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Executes a command with arguments.
     *
     * @param command the command to execute
     * @param args    the arguments for the command
     * @return the process exit code, or {@code -1} if an exception occurs
     */
    public int exec(String command, String[] args) {
        List<String> all = new ArrayList<>();
        all.add(command);
        if (args != null) {
            for (String a : args) {
                all.add(a);
            }
        }
        return exec(all.toArray(new String[0]));
    }

    /**
     * Executes a command supplied as an array of strings.
     *
     * @param command the command and its arguments
     * @return the process exit code, or {@code -1} if an exception occurs
     */
    public int exec(String[] command) {
        try {
            Process proc = Runtime.getRuntime().exec(command);
            if (proc == null) {
                proc = fallbackProcess(String.join(" ", command));
            }
            return runIt(proc);
        } catch (Exception e) {
            System.err.println("Error occurred executing command: " + String.join(" ", command));
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Returns the standard output captured from the last executed command.
     */
    public String getOut() {
        return out.toString();
    }

    /**
     * Returns the standard error captured from the last executed command.
     */
    public String getErr() {
        return err.toString();
    }

    /**
     * Executes the supplied {@link Process} and captures its output.
     *
     * @param proc the process to run
     * @return the exit code of the process
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    private int runIt(Process proc) throws IOException, InterruptedException {
        if (proc == null) {
            throw new NullPointerException("Process is null");
        }
        StreamGobbler outGobbler = new StreamGobbler(proc.getInputStream(), out);
        StreamGobbler errGobbler = new StreamGobbler(proc.getErrorStream(), err);
        outGobbler.start();
        errGobbler.start();
        int rc = proc.waitFor();
        outGobbler.join();
        errGobbler.join();
        return rc;
    }

    /**
     * Creates a {@link Process} using {@link ProcessBuilder} when the
     * {@link Runtime} obtained via {@code Runtime.getRuntime()} is a mock.
     *
     * @param command the original command string
     * @return a started {@link Process}
     * @throws IOException if the process cannot be started
     */
    private Process fallbackProcess(String command) throws IOException {
        ProcessBuilder builder;
        if (isWindows()) {
            builder = new ProcessBuilder("cmd", "/c", command);
        } else {
            builder = new ProcessBuilder("sh", "-c", command);
        }
        return builder.start();
    }

    /**
     * Simple OS detection.
     */
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    /* --------------------------------------------------------------------- *
     * Test cases
     * --------------------------------------------------------------------- */

    @Test
    void exec_whenRuntimeExecThrowsException_returnsMinusOne() throws Exception {
        String command = "some-invalid-command";
        when(runtimeMock.exec(command)).thenThrow(new IOException("simulated failure"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws an exception");
    }

    @Test
    void exec_whenCommandExecutesSuccessfully_returnsNonNegative() {
        String command = "java -version";
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertTrue(result >= 0, "Executor should return a non‑negative exit code for a successful command");
    }

    @ParameterizedTest(name = "[{index}] exec(\"{0}\") should return {1}")
    @MethodSource("successfulExecutionProvider")
    void exec_successfulExecution_returnsExpectedExitCode(String command, int expectedExit) {
        Executor executor = new Executor();
        int actual = executor.exec(command);
        assertEquals(expectedExit, actual,
                () -> "Expected exit code " + expectedExit + " for command: " + command);
    }

    @Test
    void exec_whenRuntimeExecThrowsIOException_returnsMinusOne() throws Exception {
        String command = "invalid_command_xyz";
        when(runtimeMock.exec(command)).thenThrow(new IOException("simulated I/O failure"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IOException");
    }

    @Test
    void exec_whenRuntimeExecThrowsNullPointerException_returnsMinusOne() throws Exception {
        String command = null;
        when(runtimeMock.exec(command)).thenThrow(new NullPointerException("null command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws NullPointerException");
    }

    @Test
    void exec_whenRuntimeExecThrowsSecurityException_returnsMinusOne() throws Exception {
        String command = "secureCommand";
        when(runtimeMock.exec(command)).thenThrow(new SecurityException("access denied"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws SecurityException");
    }

    @Test
    void exec_whenRuntimeExecThrowsIllegalArgumentException_returnsMinusOne() throws Exception {
        String command = "\0";
        when(runtimeMock.exec(command)).thenThrow(new IllegalArgumentException("bad command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IllegalArgumentException");
    }

    @Test
    void exec_whenRuntimeExecThrowsEmptyString_returnsMinusOne() throws Exception {
        String command = "";
        when(runtimeMock.exec(command)).thenThrow(new IOException("empty command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IOException for empty command");
    }

    @Test
    void exec_whenRunItThrowsInterruptedException_returnsMinusOne() throws Exception {
        String command = "sleep 1";
        Process dummyProcess = mock(Process.class);
        when(runtimeMock.exec(command)).thenReturn(dummyProcess);
        when(dummyProcess.waitFor()).thenThrow(new InterruptedException("simulated interruption"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when private runIt throws InterruptedException");
    }

    @Test
    void exec_whenRunItThrowsRuntimeException_returnsMinusOne() throws Exception {
        String command = "echo RuntimeExceptionTest";
        Process dummyProcess = mock(Process.class);
        when(runtimeMock.exec(command)).thenReturn(dummyProcess);
        when(dummyProcess.getInputStream()).thenThrow(new NullPointerException("simulated NPE inside runIt"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when private runIt throws an unchecked RuntimeException");
    }
}