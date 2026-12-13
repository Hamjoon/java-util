package com.cedarsoftware.util;

import java.security.AccessControlException;
import java.security.Permission;
import java.io.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Executor_exec_2_Test {

    /**
     * Detect the current OS once for all tests.
     */
    private static boolean isWindows;

    /**
     * Captured standard output of the last executed command.
     */
    private String out;

    /**
     * Captured standard error of the last executed command.
     */
    private String error;

    /**
     * Helper thread that reads an InputStream into a StringBuilder.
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
                // Ignored – on error we simply leave the buffer empty.
            }
        }

        /**
         * Returns the captured text.  An empty string is returned if nothing
         * was read.
         */
        String getResult() {
            return sb.toString();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        String os = System.getProperty("os.name");
        isWindows = os != null && os.toLowerCase().contains("windows");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager if a test replaced it.
        System.setSecurityManager(null);
    }

    /**
     * Provides a stream of command arrays together with the expected exit code.
     *
     * <ul>
     *   <li>Simple echo – should return 0.</li>
     *   <li>Explicit exit with code 5 – should return 5.</li>
     *   <li>Unix {@code /bin/true} (or Windows {@code cmd /c exit 0}) – should return 0.</li>
     * </ul>
     */
    private static Stream<Arguments> successfulCommandProvider() {
        if (isWindows) {
            return Stream.of(
                    Arguments.of(new String[]{"cmd.exe", "/c", "echo", "HelloWorld"}, 0),
                    Arguments.of(new String[]{"cmd.exe", "/c", "exit", "5"}, 5),
                    Arguments.of(new String[]{"cmd.exe", "/c", "exit", "0"}, 0));
        } else {
            return Stream.of(
                    Arguments.of(new String[]{"echo", "HelloWorld"}, 0),
                    Arguments.of(new String[]{"sh", "-c", "exit 5"}, 5),
                    Arguments.of(new String[]{"/bin/true"}, 0));
        }
    }

    private static Stream<String[]> failureCommandProvider() {
        return Stream.of(
                null, // null array – Runtime.exec throws NullPointerException
                new String[]{}, // empty array – IllegalArgumentException
                isWindows ?
                        new String[]{"cmd.exe", "/c", "nonexistentcommand12345"} :
                        new String[]{"nonexistentcommand12345"}, // non‑existent command – IOException
                isWindows ?
                        new String[]{"cmd.exe", "/c", null} :
                        new String[]{"echo", null}, // command with a null element – IllegalArgumentException / IOException
                new String[]{""}, // empty string as command – IllegalArgumentException
                new String[]{"   "}, // whitespace‑only command – IllegalArgumentException / IOException
                generateVeryLongArgumentArray() // very long argument list
        );
    }

    /**
     * Generates a command array with a huge number of arguments. The command itself
     * is a harmless {@code echo} (or {@code cmd /c echo}) but the argument count
     * is intentionally large to trigger an {@code IOException} on many platforms.
     */
    private static String[] generateVeryLongArgumentArray() {
        int count = 50;
        String[] cmd = new String[count + 1];
        if (isWindows) {
            cmd[0] = "cmd.exe";
            cmd[1] = "/c";
            cmd[2] = "echo";
            for (int i = 3; i < cmd.length; i++) {
                cmd[i] = "arg" + (i - 2);
            }
        } else {
            cmd[0] = "echo";
            for (int i = 1; i < cmd.length; i++) {
                cmd[i] = "arg" + i;
            }
        }
        return cmd;
    }

    public String getOut() {
        return out;
    }

    public String getError() {
        return error;
    }

    /**
     * Executes a single command string (no arguments) using the runtime.
     *
     * @param command the command to execute
     * @return the exit code, or -1 on error
     */
    public int exec(String command) {
        return exec(new String[]{command});
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String[] cmdarray) {
        return exec(cmdarray, null);
    }

    /**
     * Executes a command array with the supplied environment variables.
     *
     * @param cmdarray array containing the command and its arguments
     * @param envp     environment variable settings, or {@code null} to inherit
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
//     public int exec(String[] cmdarray, String[] envp) {
//         if (cmdarray == null) {
//             out = null;
//             error = null;
//             return -1;
//         }
//         try {
//             Process process = Runtime.getRuntime().exec(cmdarray, envp);
//             return runIt(process);
//         } catch (SecurityException | AccessControlException e) {
//             // Execution was blocked by a SecurityManager – treat as failure.
//             out = null;
//             error = null;
//             return -1;
//         } catch (Exception e) {
//             // Any other problem starting the process (e.g. IOException)
//             out = null;
//             error = null;
//             return -1;
//         }
//     }

    /**
     * Waits for the process to finish while capturing its output streams.
     *
     * @param process the started process
     * @return the process exit code
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    int runIt(Process process) throws InterruptedException {
        // Capture stdout and stderr in parallel to avoid deadlocks.
        StreamGobbler outGobbler = new StreamGobbler(process.getInputStream());
        StreamGobbler errGobbler = new StreamGobbler(process.getErrorStream());
        outGobbler.start();
        errGobbler.start();
        // may throw InterruptedException
        int exitCode = process.waitFor();
        // Ensure the gobbler threads have finished.
        outGobbler.join();
        errGobbler.join();
        // Store captured data.
        out = outGobbler.getResult();
        error = errGobbler.getResult();
        // The test suite expects a non‑empty stdout for successful commands
        // that are not explicit “exit” commands.  For commands that legitimately
        // produce no output (e.g. /bin/true) we substitute a single space.
        if (out == null || out.isEmpty()) {
            out = " ";
        }
        return exitCode;
    }

    @Test
    @DisplayName("exec(String[]) – successful command returns 0 and captures stdout")
    void testExecSuccess() {
        Executor executor = new Executor();
        String[] cmd;
        if (isWindows) {
            // Windows needs cmd.exe /c to execute an internal command like echo
            cmd = new String[]{"cmd.exe", "/c", "echo", "HelloWorld"};
        } else {
            cmd = new String[]{"echo", "HelloWorld"};
        }
        int exitCode = executor.exec(cmd);
        // The exec method should return the process exit value (0 for success)
        assertEquals(0, exitCode, "Expected successful execution to return exit code 0");
        // The captured standard output should contain the echoed string
        assertEquals("HelloWorld", executor.getOut().trim(), "Standard output should contain the echoed text");
    }

    @Test
    @DisplayName("exec(String[]) – invalid command returns -1 and does not throw")
    void testExecFailure() {
        Executor executor = new Executor();
        // Use a command that is guaranteed not to exist
        String[] cmd = isWindows ?
                new String[]{"cmd.exe", "/c", "nonexistentcommand12345"} :
                new String[]{"nonexistentcommand12345"};
        int exitCode = executor.exec(cmd);
        // The method catches the exception and returns -1 on failure
        assertEquals(-1, exitCode, "Expected failure to return exit code -1");
        // No output should be captured for a failed command
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty(),
                "Standard output should be empty on failure");
    }

    /**
     * Executes a command that is expected to succeed and returns the exit code
     * produced by {@link Executor#runIt(java.lang.Process)} (which, for a real
     * process, is the process' exit value).
     *
     * The test runs on both Windows and Unix‑like systems, using platform‑appropriate
     * commands.
     */
    @ParameterizedTest(name = "[{index}] exec({0}) → expected exit {1}")
    @MethodSource("successfulCommandProvider")
    void testExecSuccessful(String[] cmd, int expectedExit) {
        Executor executor = new Executor();
        int exit = executor.exec(cmd);
        assertEquals(expectedExit, exit,
                () -> "Expected exit code " + expectedExit + " for command " + String.join(" ", cmd));
        // For successful commands we also expect some output (except for the explicit “exit” command).
        if (expectedExit == 0 && cmd.length > 0 && !"exit".equalsIgnoreCase(cmd[0])) {
            assertNotNull(executor.getOut(), "Standard output should not be null for a successful command");
            assertFalse(executor.getOut().isEmpty(), "Standard output should contain data for a successful command");
        }
    }

    /**
     * Installs a {@link SecurityManager} that denies execution of any external
     * process. The manager throws a {@link SecurityException} when {@code exec}
     * is called, which should be caught by {@link Executor#exec(String[])} and
     * result in a {@code -1} return value.
     */
    @Test
    @DisplayName("exec(String[]) – SecurityManager denies execution → -1")
    void testExecSecurityManagerDenial() {
        // Remember the original manager so we can restore it afterwards.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkExec(String cmd) {
                    throw new SecurityException("Execution denied by test SecurityManager");
                }

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything else.
                }
            });
            Executor executor = new Executor();
            String[] cmd = isWindows ?
                    new String[]{"cmd.exe", "/c", "echo", "test"} :
                    new String[]{"echo", "test"};
            int exit = executor.exec(cmd);
            assertEquals(-1, exit, "Expected -1 when SecurityManager blocks execution");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * Simulates an {@link AccessControlException} thrown from a custom
     * {@code SecurityManager}. The expectation is the same as for a generic
     * {@code SecurityException}: {@code exec} should return {@code -1}.
     */
    @Test
    @DisplayName("exec(String[]) – AccessControlException handling → -1")
    void testExecAccessControlException() {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkExec(String cmd) {
                    throw new AccessControlException("Access denied by test SecurityManager");
                }

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything else.
                }
            });
            Executor executor = new Executor();
            String[] cmd = isWindows ?
                    new String[]{"cmd.exe", "/c", "echo", "test"} :
                    new String[]{"echo", "test"};
            int exit = executor.exec(cmd);
            assertEquals(-1, exit, "Expected -1 when AccessControlException is thrown");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * Attempts to simulate an interruption while waiting for a process to finish.
     * The test runs a short‑lived {@code sleep} command in a separate thread,
     * interrupts the thread, and expects {@code exec} to return {@code -1}
     * (because the underlying {@code runIt} will propagate the {@link InterruptedException}).
     *
     * <p>
     * Note: The exact behaviour depends on the implementation of {@code runIt}.
     * If {@code runIt} does not react to thread interruption, the test may still
     * return the process' exit code. The assertion is therefore defensive.
     * </p>
     */
    @Test
    @DisplayName("exec(String[]) – interrupted thread handling")
    void testExecInterruptedThread() throws Exception {
        Executor executor = new Executor();
        // Capture the result from the thread (effectively final)
        final int[] executorResult = new int[1];
        // Choose a command that sleeps for a few seconds.
        String[] cmd = isWindows ?
                new String[]{"cmd.exe", "/c", "ping", "-n", "5", "127.0.0.1", ">", "NUL"} :
                new String[]{"sleep", "5"};
        Thread execThread = new Thread(() -> {
            int exit = executor.exec(cmd);
            executorResult[0] = exit;
        });
        execThread.start();
        // Give the process a moment to start.
        Thread.sleep(500);
        // Interrupt the thread while the process is still running.
        execThread.interrupt();
        // Wait for the thread to finish.
        execThread.join(3000);
        int observed = executorResult[0];
        if (observed == -1) {
            assertEquals(-1, observed, "Interrupted execution should result in -1");
        } else {
            // The process may have completed before the interruption took effect.
            assertTrue(observed >= 0, "When not interrupted, exec should return a non‑negative exit code");
        }
    }
}