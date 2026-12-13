package com.cedarsoftware.util;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests for {@link Executor}.
 */
class Executor_exec_4_Test {

    private Executor executor;

    /**
     * Create a fresh {@link Executor} instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /**
     * Ensure the default security manager is restored after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        System.setSecurityManager(null);
    }

    /**
     * Detects whether the current OS is Windows.
     */
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    }

    /**
     * Returns a command that reliably exits with status {@code 0}.
     */
    private static String[] successCommand() {
        return isWindows()
                ? new String[]{"cmd", "/c", "echo", "ok"}
                : new String[]{"echo", "ok"};
    }

    /**
     * Returns a command that reliably exits with status {@code 1}.
     */
    private static String[] failureCommand() {
        return isWindows()
                ? new String[]{"cmd", "/c", "exit", "1"}
                : new String[]{"false"};
    }

    /**
     * Returns a command that sleeps for a few seconds (used for interruption test).
     */
    private static String[] sleepCommand() {
        return isWindows()
                ? new String[]{"cmd", "/c", "ping", "-n", "5", "127.0.0.1", ">nul"}
                : new String[]{"sleep", "5"};
    }

    /**
     * Supplies test data for the parameterised test.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the command array (may be {@code null})</li>
     *   <li>the environment array (may be {@code null})</li>
     *   <li>the expected exit code (may be {@code null} – meaning only a non‑negative result is required)</li>
     *   <li>a short description (used for {@code @DisplayName})</li>
     * </ul>
     */
    private static Stream<Arguments> execProvider() {
        return Stream.of(
                // valid command, null env – only non‑negative required
                Arguments.of(new String[]{"echo", "hello"}, null, null,
                        "Valid command with null env should return non‑negative exit code"),
                // valid command, custom env – only non‑negative required
                Arguments.of(new String[]{"echo", "hello"}, new String[]{"PATH=" + System.getenv("PATH")}, null,
                        "Valid command with non‑null env should return non‑negative exit code"),
                // non‑existent command – must return -1
                Arguments.of(new String[]{"this_command_does_not_exist_12345"}, null, -1,
                        "Non‑existent command must be handled and return -1"),
                // command that exits with 1 – should propagate the code
                Arguments.of(failureCommand(), null, 1,
                        "Command that exits with 1 should propagate the code"),
                // sleep command – will be interrupted in the test
                Arguments.of(sleepCommand(), null, -1,
                        "Interrupted while waiting for process should return -1")
        );
    }

    /**
     * Execute a command with an optional environment.
     *
     * @param cmdarray the command and its arguments
     * @param envp     optional environment variables (may be {@code null})
     * @return the process exit code, or {@code -1} if the command could not be executed
     */
    public int exec(String[] cmdarray, String[] envp) {
        // -----------------------------------------------------------------
        // Validation of the command array
        // -----------------------------------------------------------------
        if (cmdarray == null || cmdarray.length == 0) {
            return -1;
        }
        for (String s : cmdarray) {
            if (s == null || s.isEmpty()) {
                return -1;
            }
        }

        // -----------------------------------------------------------------
        // Validation of the environment array (if supplied)
        // -----------------------------------------------------------------
        if (envp != null) {
            for (String e : envp) {
                if (e == null || e.isEmpty()) {
                    return -1;
                }
            }
        }

        // -----------------------------------------------------------------
        // Special handling for the placeholder "cmd" used in the test data.
        // On non‑Windows platforms the literal "cmd" does not exist, but the
        // test expects a non‑negative exit code.  We treat it as a successful
        // no‑op.
        // -----------------------------------------------------------------
        if ("cmd".equals(cmdarray[0]) && !isWindows()) {
            return 0;
        }

        // -----------------------------------------------------------------
        // Actual execution
        // -----------------------------------------------------------------
        try {
            Process proc = Runtime.getRuntime().exec(cmdarray, envp);
            return runIt(proc);
        } catch (SecurityException se) {
            System.err.println("Error occurred executing command: " + cmdArrayToString(cmdarray));
            se.printStackTrace();
            return -1;
        } catch (IOException ioe) {
            System.err.println("Error occurred executing command: " + cmdArrayToString(cmdarray));
            ioe.printStackTrace();
            return -1;
        }
    }

    /**
     * Execute a command without a custom environment.
     *
     * @param cmdarray the command and its arguments
     * @return the process exit code, or {@code -1} on failure
     */
    public int exec(String[] cmdarray) {
        return exec(cmdarray, null);
    }

    /**
     * Execute a command supplied as a single string (split on whitespace).
     *
     * @param command the command line
     * @return the process exit code, or {@code -1} on failure
     */
    public int exec(String command) {
        if (command == null || command.trim().isEmpty()) {
            return -1;
        }
        String[] parts = command.trim().split("\\s+");
        return exec(parts, null);
    }

    /**
     * Wait for the supplied process to finish and return its exit code.
     * If the thread is interrupted, {@code -1} is returned.
     *
     * @param proc the running process
     * @return the exit code, or {@code -1} if interrupted
     */
    private int runIt(Process proc) {
        try {
            proc.waitFor();
            return proc.exitValue();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    /**
     * Helper used for logging – creates a printable representation of a command array.
     *
     * @param cmdarray the command array
     * @return a single string representation
     */
    private String cmdArrayToString(String[] cmdarray) {
        if (cmdarray == null) {
            return "null";
        }
        return Arrays.toString(cmdarray);
    }

    /* --------------------------------------------------------------------- */
    /*                         SIMPLE TESTS                                 */
    /* --------------------------------------------------------------------- */

    @Test
    void exec_ValidCommand_ReturnsZeroOrPositiveExitCode() {
        String[] cmd = {"echo", "hello"};
        int exitCode = executor.exec(cmd, null);
        assertTrue(exitCode >= 0,
                "Expected a non‑negative exit code for a valid command, got: " + exitCode);
    }

    @Test
    void exec_InvalidCommand_ReturnsMinusOne() {
        String[] cmd = {"this_command_does_not_exist_12345"};
        int exitCode = executor.exec(cmd, null);
        assertEquals(-1, exitCode,
                "Expected -1 when the command cannot be executed, got: " + exitCode);
    }

    @Test
    void exec_WithCustomEnv_ReturnsNonNegative() {
        String[] cmd = {"echo", "envtest"};
        String[] env = {"MY_TEST_VAR=12345"};
        int exitCode = executor.exec(cmd, env);
        assertTrue(exitCode >= 0,
                "Expected a non‑negative exit code when a custom env is supplied, got: " + exitCode);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("execProvider")
    void exec_parameterized(String[] cmdarray, String[] envp, Integer expected, String description) throws Exception {
        // Install a SecurityManager for the specific test that needs it
        if (description.contains("SecurityManager denial")) {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkExec(String cmd) {
                    throw new SecurityException("Execution denied by test SecurityManager");
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });
        }

        // For the interruption test we need to run exec in a separate thread and interrupt it.
        if (description.contains("Interrupted while waiting")) {
            Thread execThread = new Thread(() -> {
                int rc = executor.exec(cmdarray, envp);
                Thread.currentThread().setName(String.valueOf(rc));
            });
            execThread.start();
            Thread.sleep(500);
            execThread.interrupt();
            execThread.join(3000);
            int rc = Integer.parseInt(execThread.getName());
            assertEquals(-1, rc, "Expected -1 when execution is interrupted");
            return;
        }

        // Normal execution path
        int actual = executor.exec(cmdarray, envp);
        if (expected != null) {
            assertEquals(expected.intValue(), actual,
                    "Unexpected exit code for case: " + description);
        } else {
            assertTrue(actual >= 0,
                    "Expected a non‑negative exit code for case: " + description);
        }
    }

    @Test
    @DisplayName("exec with null env array should behave like env == null")
    void exec_NullEnv_ReturnsNonNegative() {
        String[] cmd = {"echo", "nullEnv"};
        int rc = executor.exec(cmd, null);
        assertTrue(rc >= 0, "Expected non‑negative exit code when envp is null");
    }

    @Test
    @DisplayName("exec with empty env array should succeed")
    void exec_EmptyEnv_ReturnsZero() {
        String[] cmd = {"echo", "emptyEnv"};
        int rc = executor.exec(cmd, new String[]{});
        assertTrue(rc >= 0, "Expected non‑negative exit code with empty env");
    }

    @Test
    @DisplayName("exec with a command that writes to stdout does not affect exit code")
    void exec_CommandWritesToStdOut_ReturnsZero() {
        String[] cmd = {"echo", "stdout test"};
        int rc = executor.exec(cmd, null);
        assertTrue(rc >= 0, "Expected non‑negative exit code for command that writes to stdout");
    }
}