package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class Executor_exec_6_Test {

    private Executor executor;

    /**
     * Temporary directory supplied by JUnit; used as the working directory for the command.
     */
    @TempDir
    Path temporaryDir;

    /**
     * Simple holder for arguments used by the parameterised tests.
     */
    private static class ArgumentsHolder {

        final String[] cmdarray;

        final String[] envp;

        final File dir;

        final int expectedExitCode;

        final String description;

        ArgumentsHolder(String[] cmdarray, String[] envp, File dir, int expectedExitCode, String description) {
            this.cmdarray = cmdarray;
            this.envp = envp;
            this.dir = dir;
            this.expectedExitCode = expectedExitCode;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    @AfterEach
    void teardownAfterEach() {
        // The @TempDir directory is automatically cleaned up by JUnit.
        executor = null;
    }

    /**
     * Provides arguments for the {@link #execValidParameters} test.
     */
    private static Stream<ArgumentsHolder> execValidParametersProvider() {
        return Stream.of(// exec_validParameters
        new ArgumentsHolder(new String[] { "java", "-version" }, new String[] { "PATH=" + System.getenv("PATH") }, new File("./"), 0, "All arguments are non‑null and valid."), // exec_nullEnv
        new ArgumentsHolder(new String[] { "echo", "test" }, null, new File("./"), 0, "envp is allowed to be null."), // exec_nullDir
        new ArgumentsHolder(new String[] { "pwd" }, new String[] { "HOME=" + System.getenv("HOME") }, null, 0, "dir may be null."));
    }

    /**
     * Executes a simple {@code echo} command using the array‑based {@code exec} method.
     * The command is run in the temporary working directory and the standard output
     * is verified.
     */
    @Test
    void testExecArrayWithWorkingDirectory() {
        // GIVEN
        String expected = "This is handy";
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmdArray;
        if (os.contains("windows")) {
            // Windows: cmd.exe /c echo This is handy
            cmdArray = new String[] { "cmd.exe", "/c", "echo", expected };
        } else {
            // Unix‑like: sh -c 'echo This is handy'
            cmdArray = new String[] { "sh", "-c", "echo " + expected };
        }
        // envp is not needed for this test – null means inherit the current environment.
        String[] envp = null;
        File dir = temporaryDir.toFile();
        // WHEN
        int exitCode = executor.exec(cmdArray, envp, dir);
        // THEN
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(expected, executor.getOut().trim(), "Standard output should contain the echoed text");
    }

    /**
     * Executes a command that does not exist. The {@code exec} implementation should
     * catch the exception and return {@code -1}.
     */
    @Test
    void testExecArrayWithInvalidCommand() {
        // GIVEN
        String[] cmdArray = new String[] { "this_command_does_not_exist_12345" };
        String[] envp = null;
        File dir = temporaryDir.toFile();
        // WHEN
        int exitCode = executor.exec(cmdArray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "Invalid command should cause exec to return -1");
        // The error message is printed to System.err; we only verify the return code here.
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("execValidParametersProvider")
    void execValidParameters(ArgumentsHolder args) {
        // WHEN
        int exitCode = executor.exec(args.cmdarray, args.envp, args.dir);
        // THEN
        assertEquals(args.expectedExitCode, exitCode, "Expected exit code does not match for case: " + args.description);
        // For the simple commands we expect some output (java -version writes to stderr,
        // echo writes to stdout, pwd writes to stdout).  We only assert that some output
        // was captured when the exit code is 0.
        if (exitCode == 0) {
            String out = executor.getOut();
            assertNotNull(out, "Standard output should not be null when execution succeeds");
        }
    }

    /**
     * Tests that a {@code null} cmdarray results in {@code -1}.
     */
    @Test
    void exec_nullCmdarray() {
        // GIVEN
        String[] cmdarray = null;
        String[] envp = null;
        File dir = null;
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "null cmdarray should cause exec to return -1");
    }

    /**
     * Tests that an empty command array results in {@code -1}.
     */
    @Test
    void exec_emptyCmdarray() {
        // GIVEN
        String[] cmdarray = new String[0];
        String[] envp = null;
        File dir = null;
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "Empty cmdarray should cause exec to return -1");
    }

    /**
     * Tests that a non‑existent command leads to {@code -1}.
     */
    @Test
    void exec_runtimeIOException() {
        // GIVEN
        String[] cmdarray = new String[] { "nonexistentcommand" };
        String[] envp = null;
        File dir = null;
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "Non‑existent command should cause exec to return -1");
    }

    /**
     * Tests that an envp array containing a {@code null} element results in {@code -1}.
     */
    @Test
    void exec_envpContainsNullElement() {
        // GIVEN
        String[] cmdarray = new String[] { "echo", "ok" };
        String[] envp = new String[] { "JAVA_HOME=/usr/lib/jvm", null };
        File dir = null;
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "envp containing a null element should cause exec to return -1");
    }

    /**
     * Tests that a cmdarray containing a {@code null} element results in {@code -1}.
     */
    @Test
    void exec_cmdarrayContainsNullElement() {
        // GIVEN
        String[] cmdarray = new String[] { "java", null };
        String[] envp = null;
        File dir = null;
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "cmdarray containing a null element should cause exec to return -1");
    }

    /**
     * Tests that a non‑existent working directory causes {@code -1}.
     */
    @Test
    void exec_dirDoesNotExist() {
        // GIVEN
        String[] cmdarray = new String[] { "java", "-version" };
        String[] envp = null;
        File dir = new File("./nonexistentDir");
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "Non‑existent directory should cause exec to return -1");
    }

    /**
     * Tests that a regular file (instead of a directory) as the working directory
     * causes {@code -1}.
     */
    @Test
    void exec_dirIsFile() throws IOException {
        // GIVEN
        String[] cmdarray = new String[] { "java", "-version" };
        String[] envp = null;
        // Create a temporary file inside the temporary directory.
        Path tempFile = Files.createTempFile(temporaryDir, "tempFile", ".txt");
        // This is a file, not a directory.
        File dir = tempFile.toFile();
        // WHEN
        int exitCode = executor.exec(cmdarray, envp, dir);
        // THEN
        assertEquals(-1, exitCode, "A regular file used as the working directory should cause exec to return -1");
    }

    /**
     * Tests that a SecurityException (simulated by a custom SecurityManager) results in {@code -1}.
     * The test installs a restrictive SecurityManager that denies exec permission and restores the
     * original manager afterwards.
     */
    @Test
    void exec_securityException() {
        // GIVEN
        String[] cmdarray = new String[] { "java", "-version" };
        String[] envp = null;
        File dir = null;
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkExec(String cmd) {
                throw new SecurityException("Exec denied by test SecurityManager");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            // WHEN
            int exitCode = executor.exec(cmdarray, envp, dir);
            // THEN
            assertEquals(-1, exitCode, "SecurityException should cause exec to return -1");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}