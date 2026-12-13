package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class Executor_exec_5_Test {

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /**
     * Creates a mock {@link Process} that behaves like a real process
     * returning the supplied {@code exitCode}.  The streams are empty
     * to avoid NPEs when {@code runIt} reads them.
     */
//     private static Process mockProcess(int exitCode) throws IOException {
//         Process proc = mock(Process.class);
//         when(proc.waitFor()).thenReturn(exitCode);
//         when(proc.exitValue()).thenReturn(exitCode);
//         when(proc.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         when(proc.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         when(proc.getOutputStream()).thenReturn(new ByteArrayOutputStream());
//         return proc;
//     }

    /**
     * Executes a command that prints the value of an environment variable.
     * The command is executed with a custom working directory.
     */
    @Test
    void testExec_WithEnvAndWorkingDirectory(@TempDir Path tempDir) {
        // Arrange ------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String envVarName = "TEST_VAR";
        String envVarValue = "HelloWorld";
        String[] envp = { envVarName + "=" + envVarValue };
        File workingDir = tempDir.toFile();
        String command;
        if (os.contains("windows")) {
            // Windows uses %VAR% syntax and needs cmd.exe /c
            command = "cmd.exe /c echo %" + envVarName + "%";
        } else {
            // Unix‑like shells use $VAR syntax
            command = "sh -c \"echo $" + envVarName + "\"";
        }
        // Act ----------------------------------------------------------------
        int exitCode = executor.exec(command, envp, workingDir);
        // Assert -------------------------------------------------------------
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(envVarValue, executor.getOut().trim(), "Standard output should contain the value of the environment variable");
        assertTrue(executor.getError() == null || executor.getError().isEmpty(), "Standard error should be empty");
    }

    /**
     * Group: Successful execution path.
     * Verifies that a simple command runs and that stdout is captured.
     */
    @Test
    void testSuccessfulExecutionPath() {
        // Arrange
        String command = "echo Hello";
        String[] envp = null;
        File dir = new File(".");
        // Act
        int exitCode = executor.exec(command, envp, dir);
        // Assert
        assertEquals(0, exitCode, "A successful process should return exit code 0");
        assertNotNull(executor.getOut(), "Standard output should not be null");
        assertTrue(executor.getOut().contains("Hello"), "Standard output should contain the echoed text");
        assertTrue(executor.getError() == null || executor.getError().isEmpty(), "Standard error should be empty for a successful command");
    }

    /**
     * Group: Null command handling.
     * Passing {@code null} as the command must result in -1.
     */
    @Test
    void testNullCommandHandling() {
        // Cast first argument to String to resolve overload ambiguity
        int exitCode = executor.exec((String) null, null, null);
        assertEquals(-1, exitCode, "Null command should cause method to return -1");
    }

    /**
     * Group: Empty command string.
     * An empty command is rejected by {@code Runtime.exec} and results in -1.
     */
    @Test
    void testEmptyCommandString() {
        int exitCode = executor.exec("", null, new File("."));
        assertEquals(-1, exitCode, "Empty command should cause method to return -1");
    }

    /**
     * Group: Null environment array.
     * {@code envp = null} is valid – the process should inherit the current environment.
     */
    @Test
    void testNullEnvironmentArray() {
        int exitCode = executor.exec("echo Test", null, new File("."));
        assertEquals(0, exitCode, "Command with null envp should succeed");
        assertNotNull(executor.getOut());
        assertTrue(executor.getOut().contains("Test"));
    }

    /**
     * Group: Empty environment array.
     */
    @Test
    void testEmptyEnvironmentArray() {
        int exitCode = executor.exec("echo EnvTest", new String[] {}, new File("."));
        assertEquals(0, exitCode, "Command with empty envp should succeed");
        assertNotNull(executor.getOut());
        assertTrue(executor.getOut().contains("EnvTest"));
    }

    /**
     * Group: Null working directory.
     * The current JVM working directory should be used.
     */
    @Test
    void testNullWorkingDirectory() {
        int exitCode = executor.exec("echo DirTest", null, null);
        assertEquals(0, exitCode, "Command with null dir should succeed");
        assertNotNull(executor.getOut());
        assertTrue(executor.getOut().contains("DirTest"));
    }

    /**
     * Group: Non‑existent working directory.
     */
    @Test
    void testNonExistentWorkingDirectory() {
        File nonExistent = new File("nonexistent_dir");
        int exitCode = executor.exec("echo BadDir", null, nonExistent);
        assertEquals(-1, exitCode, "Non‑existent dir should cause -1");
    }

    /**
     * Group: Directory is a regular file, not a folder.
     */
    @Test
    void testFileAsDirectory() {
        File regularFile = new File("src/main/java/com/cedarsoftware/util/Executor.java");
        // Guard against the file not being present in the test environment
        assumeTrue(regularFile.exists(), "Source file must exist for this test");
        int exitCode = executor.exec("echo FileAsDir", null, regularFile);
        assertEquals(-1, exitCode, "Passing a regular file as dir should return -1");
    }

    /**
     * Group: Command that throws IOException (command not found).
     */
    @Test
    void testCommandThatThrowsIOException() {
        int exitCode = executor.exec("nonexistentcommand", null, new File("."));
        assertEquals(-1, exitCode, "Non‑existent command should result in -1");
    }

    /**
     * Group: SecurityException from Runtime.exec.
     * A custom {@link SecurityManager} that forbids exec is installed for the duration
     * of the test.  The original manager is restored afterwards.
     */
    @Test
    void testSecurityExceptionFromRuntimeExec() {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkExec(String cmd) {
                    throw new SecurityException("exec denied");
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });
            int exitCode = executor.exec("echo Secure", null, new File("."));
            assertEquals(-1, exitCode, "SecurityException should lead to -1");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * Group: runIt throws InterruptedException.
     * The private {@code runIt} method is exercised indirectly by mocking the
     * {@link Process} returned from {@code Runtime.exec} so that {@code waitFor()}
     * throws {@link InterruptedException}.  Mockito's static mocking of
     * {@code Runtime.getRuntime()} is used to inject the mock.
     */
//     @Test
//     void testRunItThrowsInterruptedException() throws Exception {
//         // Mock a Process whose waitFor() throws InterruptedException
//         Process badProc = mock(Process.class);
//         when(badProc.waitFor()).thenThrow(new InterruptedException("interrupted"));
//         when(badProc.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         when(badProc.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
//         when(badProc.getOutputStream()).thenReturn(new ByteArrayOutputStream());
//         // Mock Runtime to return the bad Process
//         Runtime mockRuntime = mock(Runtime.class);
//         when(mockRuntime.exec(anyString(), any(String[].class), any(File.class))).thenReturn(badProc);
//         try (MockedStatic<Runtime> mocked = Mockito.mockStatic(Runtime.class)) {
//             mocked.when(Runtime::getRuntime).thenReturn(mockRuntime);
//             int exitCode = executor.exec("echo Interrupt", null, new File("."));
//             assertEquals(-1, exitCode, "InterruptedException from runIt should cause -1");
//         }
//     }

    /**
     * Group: Process exits with non‑zero status.
     * A mock {@link Process} returning exit code 5 is injected via static mocking.
     */
//     @Test
//     void testProcessExitsWithNonZeroStatus() throws Exception {
//         Process proc = mockProcess(5);
//         Runtime mockRuntime = mock(Runtime.class);
//         when(mockRuntime.exec(anyString(), any(String[].class), any(File.class))).thenReturn(proc);
//         try (MockedStatic<Runtime> mocked = Mockito.mockStatic(Runtime.class)) {
//             mocked.when(Runtime::getRuntime).thenReturn(mockRuntime);
//             int exitCode = executor.exec("java -cp . ExitWithCode 5", null, new File("."));
//             assertEquals(5, exitCode, "The exit code from runIt should be propagated");
//         }
//     }

    /**
     * Group: Null element in environment array.
     */
    @Test
    void testNullElementInEnvironmentArray() {
        String[] envp = new String[] { "PATH=/usr/bin", null };
        int exitCode = executor.exec("echo TestNullEnv", envp, new File("."));
        assertEquals(-1, exitCode, "Null entry in envp should cause -1");
    }

    /**
     * Group: Inaccessible working directory.
     * On Unix systems {@code /root} is typically inaccessible for non‑privileged users.
     * The test is skipped on Windows where the path does not make sense.
     */
    @Test
    void testInaccessibleWorkingDirectory(@TempDir Path tempDir) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            // Skip – Windows does not have a standard protected directory like /root
            return;
        }
        File dir = new File("/root");
        int exitCode = executor.exec("echo InaccessibleDir", null, dir);
        assertEquals(-1, exitCode, "Inaccessible directory should result in -1");
    }

    /**
     * Group: Command with illegal characters (null character).
     */
    @Test
    void testCommandWithIllegalCharacters() {
        // The string contains an embedded null character (\u0000)
        String command = "echo\u0000Bad";
        int exitCode = executor.exec(command, null, new File("."));
        assertEquals(-1, exitCode, "Command containing null char should return -1");
    }
}