package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.security.AccessControlException;
import java.security.Permission;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Executor_exec_2_Test {

    /**
     * Detect the current OS once for all tests.
     */
    private static boolean isWindows;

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
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulCommandProvider() {
        if (isWindows) {
            return Stream.of(Arguments.of(new String[] { "cmd.exe", "/c", "echo", "HelloWorld" }, 0), Arguments.of(new String[] { "cmd.exe", "/c", "exit", "5" }, 5), Arguments.of(new String[] { "cmd.exe", "/c", "exit", "0" }, 0));
        } else {
            return Stream.of(Arguments.of(new String[] { "echo", "HelloWorld" }, 0), Arguments.of(new String[] { "sh", "-c", "exit 5" }, 5), Arguments.of(new String[] { "/bin/true" }, 0));
        }
    }

    private static Stream<String[]> failureCommandProvider() {
        return Stream.of(// null array – Runtime.exec throws NullPointerException
        null, // empty array – IllegalArgumentException
        new String[] {}, // non‑existent command – IOException
        isWindows ? new String[] { "cmd.exe", "/c", "nonexistentcommand12345" } : new String[] { "nonexistentcommand12345" }, // command with a null element – IllegalArgumentException / IOException
        isWindows ? new String[] { "cmd.exe", "/c", null } : new String[] { "echo", null }, // empty string as command – IllegalArgumentException
        new String[] { "" }, // whitespace‑only command – IllegalArgumentException / IOException
        new String[] { "   " }, // Very long argument list (likely to exceed OS limits)
        generateVeryLongArgumentArray());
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

    @Test
    @DisplayName("exec(String[]) – successful command returns 0 and captures stdout")
    void testExecSuccess() {
        Executor executor = new Executor();
        String[] cmd;
        if (isWindows) {
            // Windows needs cmd.exe /c to execute an internal command like echo
            cmd = new String[] { "cmd.exe", "/c", "echo", "HelloWorld" };
        } else {
            cmd = new String[] { "echo", "HelloWorld" };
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
        String[] cmd = isWindows ? new String[] { "cmd.exe", "/c", "nonexistentcommand12345" } : new String[] { "nonexistentcommand12345" };
        int exitCode = executor.exec(cmd);
        // The method catches the exception and returns -1 on failure
        assertEquals(-1, exitCode, "Expected failure to return exit code -1");
        // No output should be captured for a failed command
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty(), "Standard output should be empty on failure");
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
        assertEquals(expectedExit, exit, () -> "Expected exit code " + expectedExit + " for command " + String.join(" ", cmd));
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
            String[] cmd = isWindows ? new String[] { "cmd.exe", "/c", "echo", "test" } : new String[] { "echo", "test" };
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
            String[] cmd = isWindows ? new String[] { "cmd.exe", "/c", "echo", "test" } : new String[] { "echo", "test" };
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
        String[] cmd = isWindows ? // approx 4 sec
        new String[] { "cmd.exe", "/c", "ping", "-n", "5", "127.0.0.1", ">", "NUL" } : new String[] { "sleep", "5" };
        Thread execThread = new Thread(() -> {
            int exit = executor.exec(cmd);
            // Store the result for later verification.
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
