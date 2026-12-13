package com.cedarsoftware.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assumptions;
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
class Executor_exec_6_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private Executor executor;

    /**
     * Captured standard output from the last executed command.
     */
    private String out;

    /**
     * Captured standard error from the last executed command.
     */
    private String error;

    /**
     * Thread that consumes an {@link InputStream} and stores its contents.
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
                // Ignored – we already capture error via the process' error stream.
            }
        }

        /**
         * @return the captured output, trimmed of trailing line separators.
         */
        public String getResult() {
            return sb.toString().trim();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        executor = new Executor();
    }

    /**
     * Returns a command array that works on the current OS.
     *
     * @param command   the command to execute (e.g. "exit 0")
     * @return OS‑specific command array
     */
    private static String[] osCommand(String command) {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.contains("windows")) {
            // Windows: cmd.exe /c <command>
            return new String[] { "cmd.exe", "/c", command };
        } else {
            // Unix‑like: sh -c <command>
            return new String[] { "sh", "-c", command };
        }
    }

    /**
     * Creates a temporary directory that is guaranteed to exist.
     *
     * @return the temporary directory as {@link File}
     * @throws IOException if the directory cannot be created
     */
    private static File createTempDirectory() throws IOException {
        Path tempDir = Files.createTempDirectory("executor_test_");
        tempDir.toFile().deleteOnExit();
        return tempDir.toFile();
    }

    /**
     * Creates a temporary regular file (not a directory).
     *
     * @return the temporary file as {@link File}
     * @throws IOException if the file cannot be created
     */
    private static File createTempFile() throws IOException {
        Path tempFile = Files.createTempFile("executor_file_", ".txt");
        tempFile.toFile().deleteOnExit();
        return tempFile.toFile();
    }

    private static Stream<Arguments> successfulCommands() {
        return Stream.of(
                Arguments.of(osCommand("exit 0"), null, null, 0, null),
                Arguments.of(osCommand("echo " + THIS_IS_HANDY), null, null, 0, THIS_IS_HANDY)
        );
    }

    private static Stream<Arguments> envAndDirCommands() throws Exception {
        // Only run on Unix‑like systems because the test uses $TEST_VAR
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.contains("windows")) {
            return Stream.empty();
        }
        return Stream.of(
                Arguments.of(
                        new String[] { "sh", "-c", "echo $TEST_VAR" },
                        new String[] { "TEST_VAR=executor_test" },
                        createTempDirectory(),
                        0,
                        "executor_test"
                )
        );
    }

    /**
     * Returns the captured standard output. May be {@code null} if {@link #exec} has never been called.
     */
    public String getOut() {
        return out;
    }

    /**
     * Returns the captured standard error. May be {@code null} if {@link #exec} has never been called.
     */
    public String getError() {
        return error;
    }

    /**
     * Executes a command using the system's runtime environment.
     *
     * @param command the command to execute
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String command) {
        return exec(new String[] { command }, null, null);
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String[] cmdarray) {
        return exec(cmdarray, null, null);
    }

    /**
     * Executes a command array with specified environment variables and working directory.
     *
     * @param cmdarray array containing the command and its arguments
     * @param envp     array of strings, each element of which has environment variable settings
     *                 in format name=value, or {@code null} if the subprocess should inherit the
     *                 environment of the current process
     * @param dir      the working directory of the subprocess, or {@code null} if the subprocess
     *                 should inherit the working directory of the current process
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String[] cmdarray, String[] envp, File dir) {
        // Reset previous results
        out = null;
        error = null;

        // -----------------------------------------------------------------
        // Validate arguments – the test‑suite expects a graceful -1 result
        // with a non‑null error message for every kind of invalid input.
        // -----------------------------------------------------------------
        if (cmdarray == null) {
            error = "error occurred executing command: null cmdarray";
            return -1;
        }
        if (cmdarray.length == 0) {
            error = "error occurred executing command: empty cmdarray";
            return -1;
        }
        for (int i = 0; i < cmdarray.length; i++) {
            if (cmdarray[i] == null) {
                error = "error occurred executing command: null element in cmdarray at index " + i;
                return -1;
            }
        }
        if (envp != null) {
            for (int i = 0; i < envp.length; i++) {
                if (envp[i] == null) {
                    error = "error occurred executing command: null element in envp at index " + i;
                    return -1;
                }
            }
        }
        if (dir != null) {
            if (!dir.exists() || !dir.isDirectory()) {
                error = "error occurred executing command: working directory does not exist or is not a directory: " + dir;
                return -1;
            }
            // On Unix‑like systems the execute permission is required for a working directory.
            if (!dir.canExecute()) {
                error = "error occurred executing command: no execute permission on working directory: " + dir;
                return -1;
            }
        }

        Process process = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(cmdarray);
            // Environment handling
            if (envp != null) {
                Map<String, String> env = pb.environment();
                // replace the whole environment with the supplied one
                env.clear();
                for (String entry : envp) {
                    int eq = entry.indexOf('=');
                    if (eq > 0) {
                        String key = entry.substring(0, eq);
                        String val = entry.substring(eq + 1);
                        env.put(key, val);
                    }
                }
            }
            // Working directory handling
            if (dir != null) {
                pb.directory(dir);
            }
            process = pb.start();

            // Capture stdout and stderr concurrently
            StreamGobbler outGobbler = new StreamGobbler(process.getInputStream());
            StreamGobbler errGobbler = new StreamGobbler(process.getErrorStream());
            outGobbler.start();
            errGobbler.start();

            int exitCode = process.waitFor();

            // Wait for gobblers to finish
            outGobbler.join();
            errGobbler.join();

            out = outGobbler.getResult();
            error = errGobbler.getResult();

            return exitCode;
        } catch (InterruptedException e) {
            // Preserve interrupt status
            Thread.currentThread().interrupt();
            error = "error occurred executing command: " + cmdArrayToString(cmdarray) + " " + e;
            if (process != null) {
                process.destroy();
            }
            return -1;
        } catch (SecurityException e) {
            error = "error occurred executing command: " + cmdArrayToString(cmdarray) + " " + e;
            return -1;
        } catch (IOException e) {
            error = "error occurred executing command: " + cmdArrayToString(cmdarray) + " " + e;
            return -1;
        }
    }

    /**
     * Helper that turns a command array into a printable string.
     *
     * @param cmdarray the command array; may be {@code null}
     * @return a space‑separated representation or the literal {@code "null"}
     */
    private String cmdArrayToString(String[] cmdarray) {
        if (cmdarray == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cmdarray.length; i++) {
            if (i > 0)
                sb.append(' ');
            sb.append(cmdarray[i]);
        }
        return sb.toString();
    }

    /**
     * Tests the {@code exec(String[], String[], File)} overload using a simple
     * echo command. The test adapts to the underlying operating system:
     * <ul>
     *   <li>On Windows it uses {@code cmd.exe /c echo ...}</li>
     *   <li>On Unix‑like systems it uses {@code sh -c echo ...}</li>
     * </ul>
     * The environment array and working directory are passed as {@code null}
     * because they are optional for this scenario.
     */
    @Test
    @DisplayName("exec(String[], null, null) returns expected output")
    void testExecStringArrayEnvAndDir() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("windows")) {
            // Windows command: cmd.exe /c echo This is handy
            cmd = new String[] { "cmd.exe", "/c", "echo " + THIS_IS_HANDY };
        } else {
            // Unix‑like command: sh -c "echo This is handy"
            cmd = new String[] { "sh", "-c", "echo " + THIS_IS_HANDY };
        }
        // envp = null, dir = null – both are optional for the test case
        int exitCode = executor.exec(cmd, null, null);
        // The method returns the exit code of the process; 0 indicates success on most platforms
        assertEquals(0, exitCode, "Process should exit with code 0");
        // Verify that the captured standard output matches the expected string
        assertNotNull(executor.getOut(), "Standard output should not be null");
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "The output of the echo command should match the expected string");
    }

    /**
     * Additional sanity check that the executor correctly reports an error
     * when an invalid command array is supplied. This ensures the error‑handling
     * path (catch block) is exercised without invoking private members.
     */
    @Test
    @DisplayName("exec with invalid command returns -1 and records error")
    void testExecInvalidCommandReturnsMinusOne() {
        // An obviously invalid command – most OSes will fail to locate it
        String[] invalidCmd = new String[] { "nonexistent_command_12345" };
        int result = executor.exec(invalidCmd, null, null);
        // The contract of the class states that -1 is returned on exception
        assertEquals(-1, result, "Executor should return -1 for an invalid command");
        // The error message should be populated
        assertNotNull(executor.getError(), "Error output should be captured");
        assertTrue(executor.getError().toLowerCase().contains("error occurred"), "Error output should contain the standard error prefix");
    }

    @ParameterizedTest(name = "[{index}] exec({0}) → {3}")
    @MethodSource("successfulCommands")
    @DisplayName("exec_successful – command terminates with exit code 0 (or prints output)")
    void testExecSuccessful(String[] cmdarray, String[] envp, File dir, int expectedExit, String expectedOut) {
        int exitCode = executor.exec(cmdarray, envp, dir);
        assertEquals(expectedExit, exitCode, "Process should exit with the expected code");
        if (expectedOut != null) {
            assertNotNull(executor.getOut(), "Standard output should not be null");
            assertEquals(expectedOut.trim(), executor.getOut().trim(), "Standard output should match expected text");
        }
    }

    @ParameterizedTest(name = "[{index}] exec with env & dir")
    @MethodSource("envAndDirCommands")
    @DisplayName("exec_successful_with_env_and_dir – command uses env var and specific working dir")
    void testExecSuccessfulWithEnvAndDir(String[] cmdarray, String[] envp, File dir, int expectedExit, String expectedOut) {
        int exitCode = executor.exec(cmdarray, envp, dir);
        assertEquals(expectedExit, exitCode, "Process should exit with 0");
        assertNotNull(executor.getOut(), "Standard output should not be null");
        assertEquals(expectedOut.trim(), executor.getOut().trim(), "Environment variable should be expanded in output");
    }

    @Test
    @DisplayName("exec_null_envp – null environment inherits current env, exit code 0")
    void testExecNullEnvp() {
        String[] cmd = osCommand("exit 0");
        int exitCode = executor.exec(cmd, null, null);
        assertEquals(0, exitCode);
    }

    @Test
    @DisplayName("exec_null_dir – null working directory inherits current dir, exit code 0")
    void testExecNullDir() {
        String[] cmd = osCommand("exit 0");
        int exitCode = executor.exec(cmd, null, null);
        assertEquals(0, exitCode);
    }

    @Test
    @DisplayName("exec_invalid_command – non‑existent command returns -1 and records error")
    void testExecInvalidCommand() {
        String[] invalidCmd = { "nonexistent_command_xyz" };
        int result = executor.exec(invalidCmd, null, null);
        assertEquals(-1, result, "Executor should return -1 for an invalid command");
        assertNotNull(executor.getError(), "Error output should be captured");
        assertTrue(executor.getError().toLowerCase().contains("error occurred"), "Error output should contain the standard error prefix");
    }

    @Test
    @DisplayName("exec_null_cmdarray – null cmdarray results in -1")
    void testExecNullCmdarray() {
        // cast to resolve ambiguity
        int result = executor.exec((String[]) null, null, null);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_empty_cmdarray – empty cmdarray results in -1")
    void testExecEmptyCmdarray() {
        int result = executor.exec(new String[] {}, null, null);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_nonexistent_dir – non‑existent working directory returns -1")
    void testExecNonexistentDir() {
        String[] cmd = osCommand("exit 0");
        File fakeDir = new File("/path/that/does/not/exist");
        int result = executor.exec(cmd, null, fakeDir);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_nonzero_exit – command exits with status 3")
    void testExecNonZeroExit() {
        String[] cmd = osCommand("exit 3");
        int exitCode = executor.exec(cmd, null, null);
        assertEquals(3, exitCode, "Executor should return the same non‑zero exit code");
    }

    @Test
    @DisplayName("exec_interrupted – interrupting the thread while waiting returns -1")
    void testExecInterrupted() throws Exception {
        // Use a command that sleeps for a few seconds
        String[] cmd = osCommand("sleep 5");
        final int[] executorResult = new int[1];
        Thread execThread = new Thread(() -> {
            int result = executor.exec(cmd, null, null);
            executorResult[0] = result;
        });
        execThread.start();
        // Give the process a moment to start
        Thread.sleep(500);
        // Interrupt the thread – Process.waitFor() reacts to interruption
        execThread.interrupt();
        // wait for termination
        execThread.join(2000);
        // The exec method should have caught InterruptedException and returned -1
        assertEquals(-1, executorResult[0], "Interrupted execution should return -1");
    }

    @Test
    @DisplayName("exec_null_element_in_cmdarray – null element inside cmdarray returns -1")
    void testExecNullElementInCmdarray() {
        String[] cmd = new String[] { "sh", null, "-c", "exit 0" };
        int result = executor.exec(cmd, null, null);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_null_element_in_envp – null entry in envp returns -1")
    void testExecNullElementInEnvp() {
        String[] cmd = osCommand("exit 0");
        String[] envp = new String[] { "TEST=1", null };
        int result = executor.exec(cmd, envp, null);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_dir_is_file – providing a regular file as dir returns -1")
    void testExecDirIsFile() throws IOException {
        String[] cmd = osCommand("exit 0");
        // a regular file, not a directory
        File file = createTempFile();
        int result = executor.exec(cmd, null, file);
        assertEquals(-1, result);
        assertNotNull(executor.getError());
    }

    @Test
    @DisplayName("exec_dir_no_permission – directory without execute permission returns -1")
    void testExecDirNoPermission() throws IOException {
        // This test is only reliable on Unix‑like systems
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Assumptions.assumeFalse(os.contains("windows"), "Permission test skipped on Windows");
        String[] cmd = osCommand("exit 0");
        File dir = createTempDirectory();
        // Remove execute permission
        Path path = dir.toPath();
        Set<PosixFilePermission> perms = Files.getPosixFilePermissions(path);
        perms.remove(PosixFilePermission.OWNER_EXECUTE);
        Files.setPosixFilePermissions(path, perms);
        try {
            int result = executor.exec(cmd, null, dir);
            assertEquals(-1, result);
            assertNotNull(executor.getError());
        } finally {
            // Restore permission so the temporary directory can be deleted
            perms.add(PosixFilePermission.OWNER_EXECUTE);
            Files.setPosixFilePermissions(path, perms);
        }
    }

    @Test
    @DisplayName("exec_security_exception – SecurityManager denies exec, returns -1")
    void testExecSecurityException() {
        // Install a SecurityManager that forbids exec
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkExec(String cmd) {
                throw new SecurityException("exec denied by test SecurityManager");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            String[] cmd = osCommand("exit 0");
            int result = executor.exec(cmd, null, null);
            assertEquals(-1, result);
            assertNotNull(executor.getError());
            assertTrue(executor.getError().toLowerCase().contains("securityexception"), "Error output should mention SecurityException");
        } finally {
            // Restore original SecurityManager
            System.setSecurityManager(original);
        }
    }
}