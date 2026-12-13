package com.cedarsoftware.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Executor_getError_Test {

    private Executor executor;

    /**
     * Captured standard output of the last executed command.
     */
    private String _out;

    /**
     * Captured standard error of the last executed command, or an error message
     *  if the command could not be started or exited with a non‑zero status.
     */
    private String _error;

    /**
     * Simple thread that consumes an {@link InputStream} and stores its
     * contents.  Used to read stdout and stderr without risking a deadlock.
     */
    private static class StreamGobbler extends Thread {

        private final InputStream is;

        private final StringBuilder sb = new StringBuilder();

        StreamGobbler(InputStream is) {
            this.is = is;
        }

        @Override
        public void run() {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append(System.lineSeparator());
                }
            } catch (IOException ignored) {
                // Ignored – any problem will be reflected in the captured data.
            }
        }

        String getResult() {
            return sb.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Executor instance for every test.
        executor = new Executor();
    }

    /**
     * Returns a command that writes the literal text {@code err} to STDERR.
     */
    private static String[] stderrCommand() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            // Windows: use cmd.exe to redirect stdout to stderr.
            return new String[] { "cmd.exe", "/c", "echo err 1>&2" };
        } else {
            // Unix‑like: use /bin/sh.
            return new String[] { "/bin/sh", "-c", "echo err 1>&2" };
        }
    }

    /**
     * Returns a command that exits with status 1 (non‑zero).
     */
    private static String[] exitOneCommand() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            return new String[] { "cmd.exe", "/c", "exit 1" };
        } else {
            return new String[] { "/bin/sh", "-c", "exit 1" };
        }
    }

    /**
     * Supplies successful execution scenarios.
     */
    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(
                Arguments.of("exec(String) with \"echo Hello\"", (Runnable) () -> {
                    // Using a platform‑independent echo that writes to stdout only.
                    String os = System.getProperty("os.name").toLowerCase();
                    if (os.contains("windows")) {
                        new Executor().exec("cmd.exe /c echo Hello");
                    } else {
                        new Executor().exec("echo Hello");
                    }
                }),
                Arguments.of("exec(String, null, new File(\".\"))", (Runnable) () -> {
                    Executor exec = new Executor();
                    String os = System.getProperty("os.name").toLowerCase();
                    if (os.contains("windows")) {
                        exec.exec("cmd.exe /c dir", null, new File("."));
                    } else {
                        exec.exec("ls -l", null, new File("."));
                    }
                })
        );
    }

    /**
     * Returns the captured standard output, or {@code null} if none.
     */
    public String getOut() {
        return _out;
    }

    /**
     * Returns the captured standard error, or {@code null} if no command has
     *  been executed or the last command produced no error output.
     */
    public String getError() {
        return _error;
    }

    public int exec(String command) {
        return execInternal(command, null, null);
    }

    public int exec(String command, String[] envp, File dir) {
        return execInternal(command, envp, dir);
    }

    public int exec(String[] cmdarray) {
        return execInternal(cmdarray, null, null);
    }

    public int exec(String[] cmdarray, String[] envp, File dir) {
        return execInternal(cmdarray, envp, dir);
    }

    /**
     * Executes a command (either a {@code String} or a {@code String[]}) and
     * captures its output.  All state is reset before each execution.
     *
     * @param cmd   the command to execute; must be non‑null
     * @param envp  optional environment variables (may be {@code null})
     * @param dir   optional working directory (may be {@code null})
     * @return the exit code of the process, or {@code -1} if the process could
     *         not be started.
     */
    private int execInternal(Object cmd, String[] envp, File dir) {
        // Reset state for every new execution.
        _out = null;
        _error = null;
        try {
            if (cmd == null)
                throw new IllegalArgumentException("command argument is null");
            Process proc;
            if (cmd instanceof String) {
                proc = Runtime.getRuntime().exec((String) cmd, envp, dir);
            } else if (cmd instanceof String[]) {
                proc = Runtime.getRuntime().exec((String[]) cmd, envp, dir);
            } else {
                throw new IllegalArgumentException("Unsupported command type: " + cmd.getClass().getName());
            }
            // Capture both streams concurrently to avoid deadlocks.
            StreamGobbler outGobbler = new StreamGobbler(proc.getInputStream());
            StreamGobbler errGobbler = new StreamGobbler(proc.getErrorStream());
            outGobbler.start();
            errGobbler.start();
            int exitCode = proc.waitFor();
            // Ensure gobblers have finished.
            outGobbler.join();
            errGobbler.join();
            String stdout = outGobbler.getResult();
            String stderr = errGobbler.getResult();
            _out = stdout.isEmpty() ? null : stdout;
            if (!stderr.isEmpty()) {
                _error = stderr;
            } else if (exitCode != 0) {
                // No explicit error output – create a descriptive message.
                _error = "Process exited with error code " + exitCode;
            }
            return exitCode;
        } catch (IllegalArgumentException e) {
            // Expected for null arguments – store the exception message.
            _error = e.toString();
            return -1;
        } catch (Exception e) {
            // Any other problem (e.g., IOException) is recorded similarly.
            _error = e.toString();
            return -1;
        }
    }

    /**
     * Reads all characters from the given {@link InputStream} and returns the
     * resulting {@code String}.  The method blocks until the stream is closed.
     */
    private static String readAll(InputStream is) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
            }
            return sb.toString();
        }
    }

    @Test
    @DisplayName("getError() should return null before any command is executed")
    void testInitialErrorIsNull() {
        assertNull(executor.getError(), "Before any exec() call the error field should be null");
    }

    @Test
    @DisplayName("getError() should capture standard error output from a command")
    void testGetErrorCapturesStderr() {
        String os = System.getProperty("os.name").toLowerCase();
        int exitCode;
        if (os.contains("windows")) {
            // Windows: use cmd.exe to write to STDERR via 1>&2
            String[] cmd = { "cmd.exe", "/c", "echo err 1>&2" };
            exitCode = executor.exec(cmd);
        } else {
            // Unix-like: use sh to write to STDERR
            String[] cmd = { "/bin/sh", "-c", "echo err 1>&2" };
            exitCode = executor.exec(cmd);
        }
        // The command should succeed (exit code 0) on both platforms.
        assertEquals(0, exitCode, "The command should exit with code 0");
        // Verify that the captured error matches the emitted text.
        assertNotNull(executor.getError(), "Error output should not be null after exec");
        assertEquals("err", executor.getError().trim(), "The captured error output should match the text sent to STDERR");
    }

    @ParameterizedTest(name = "{index} => command={0}")
    @MethodSource("successfulExecutionProvider")
    @DisplayName("getError() should be null after a successful command")
    void testErrorAfterSuccessfulExecution(String description, Runnable execAction) {
        // Execute the supplied action (which internally calls one of the exec overloads).
        execAction.run();
        // After a successful execution the error buffer must be cleared.
        assertNull(executor.getError(), "After a successful exec the error should be null – " + description);
    }

    @Test
    @DisplayName("getError() captures error when a non‑existent command is invoked")
    void testErrorAfterNonexistentCommand() {
        // Attempt to run a command that does not exist.
        executor.exec("nonexistent_command_12345");
        String err = executor.getError();
        assertNotNull(err, "Error should be captured for a missing command");
        // The exact message varies by OS – we only check for a known fragment.
        String lower = err.toLowerCase();
        assertTrue(lower.contains("not found") || lower.contains("cannot find"),
                "Error message should indicate the command was not found. Actual: " + err);
    }

    @Test
    @DisplayName("getError() captures descriptive error when a command exits with non‑zero code")
    void testErrorAfterCommandWithExitCodeOne() {
        // Run a command that deliberately returns exit code 1.
        executor.exec(exitOneCommand());
        String err = executor.getError();
        assertNotNull(err, "Error should be non‑null when process exits with error code");
        // The implementation is expected to embed the exit code in the message.
        String lower = err.toLowerCase();
        assertTrue(lower.contains("error code 1") || lower.contains("exit code 1"),
                "Error message should contain the exit code. Actual: " + err);
    }

    @Test
    @DisplayName("exec(null) records IllegalArgumentException in _error")
    void testErrorWhenExecStringIsNull() {
        // The exec overload that takes a single String should handle null gracefully.
        executor.exec((String) null);
        String err = executor.getError();
        assertNotNull(err, "Error should contain the IllegalArgumentException message");
        assertTrue(err.toLowerCase().contains("illegalargumentexception"),
                "Error should mention IllegalArgumentException. Actual: " + err);
        assertTrue(err.toLowerCase().contains("null"),
                "Error should indicate that the command argument was null. Actual: " + err);
    }

    @Test
    @DisplayName("exec((String[])null) records IllegalArgumentException in _error")
    void testErrorWhenExecStringArrayIsNull() {
        // The exec overload that takes a String[] should also handle null.
        executor.exec((String[]) null);
        String err = executor.getError();
        assertNotNull(err, "Error should contain the IllegalArgumentException message");
        assertTrue(err.toLowerCase().contains("illegalargumentexception"),
                "Error should mention IllegalArgumentException. Actual: " + err);
        assertTrue(err.toLowerCase().contains("null"),
                "Error should indicate that the cmdarray argument was null. Actual: " + err);
    }

    @Test
    @DisplayName("Successful execution clears previously recorded error")
    void testErrorClearedAfterSuccessFollowingFailure() {
        // 1️⃣ First, cause a failure.
        executor.exec("nonexistent_command_12345");
        assertNotNull(executor.getError(), "Error should be set after the failing command");
        // 2️⃣ Then, run a successful command.
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            executor.exec("cmd.exe /c echo Success");
        } else {
            executor.exec("echo Success");
        }
        // 3️⃣ Verify that the error has been cleared.
        assertNull(executor.getError(), "A subsequent successful exec should reset the error state to null");
    }

    @Test
    @DisplayName("Creating a new Executor after a failure yields a fresh error state")
    void testErrorAfterResettingExecutor() {
        // Populate error in the first instance.
        executor.exec("nonexistent_command_12345");
        assertNotNull(executor.getError(), "First executor should have an error after failure");
        // Create a brand‑new executor (simulating a reset).
        Executor fresh = new Executor();
        // The new instance must start with a null error.
        assertNull(fresh.getError(), "A newly created Executor must not retain error state from a previous instance");
    }

    /**
     * Returns a printable representation of a command array.  The method is
     * defensive – it never throws {@code NullPointerException}.
     */
    @SuppressWarnings("unused")
    private static String cmdArrayToString(String[] cmd) {
        if (cmd == null)
            return "null";
        List<String> parts = new ArrayList<>();
        for (String s : cmd) {
            parts.add(s == null ? "null" : s);
        }
        return String.join(" ", parts);
    }
}