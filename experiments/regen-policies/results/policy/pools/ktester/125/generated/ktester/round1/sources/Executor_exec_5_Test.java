package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.*;
import java.nio.file.*;
import java.security.Permission;
import java.util.Comparator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

// import org.powermock.api.mockito.PowerMockito;
// import org.powermock.core.classloader.annotations.PrepareForTest;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
@ExtendWith(MockitoExtension.class)
// @PrepareForTest(Runtime.class)
class Executor_exec_5_Test {

    /**
     * Temporary working directory used for the tests
     */
    private static Path tempDir;

    /**
     * Instance of the class under test
     */
    private Executor executor;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will be used as the working directory for the exec calls
        tempDir = Files.createTempDirectory("executor-test-");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid state leakage (e.g., previous stdout/stderr)
        executor = new Executor();
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory created for the tests
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }

    /**
     * Data provider for {@link #testExecWithMockedRuntime(...)}.
     */
    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(
                Arguments.of(
                        "echo Hello World",
                        new String[]{"PATH=/usr/bin", "LANG=en_US.UTF-8"},
                        new File("/tmp"),
                        0),
                Arguments.of(
                        "ls -l",
                        null,
                        null,
                        5)
        );
    }

    /**
     * Verifies that {@link Executor#exec(String, String[], File)} correctly launches a process,
     * respects the supplied environment variables and working directory, and captures the
     * standard output.
     */
    @Test
    void testExecWithEnvAndWorkingDirectory() {
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        String[] envp;
        if (os.contains("windows")) {
            // Windows uses %VAR% syntax for environment variables
            command = "cmd.exe /c echo %TEST_VAR%";
            envp = new String[]{"TEST_VAR=HelloWorld"};
        } else {
            // Unix‑like systems use $VAR syntax; we need a shell to expand it
            command = "sh -c \"echo $TEST_VAR\"";
            envp = new String[]{"TEST_VAR=HelloWorld"};
        }
        // Execute the command inside the temporary directory
        int exitCode = executor.exec(command, envp, tempDir.toFile());
        // The command should succeed (exit code 0) and produce the expected output
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals("HelloWorld", executor.getOut().trim(), "Standard output should contain the value of TEST_VAR");
    }

    /* --------------------------------------------------------------
     *  Successful execution – real process (echo) – verifies stdout.
     * -------------------------------------------------------------- */
    @Test
    void testExecRealProcessCapturesOutput() {
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        // inherit environment
        String[] envp = null;
        // use temporary directory
        File dir = tempDir.toFile();
        if (os.contains("windows")) {
            command = "cmd.exe /c echo HelloWorld";
        } else {
            command = "sh -c \"echo HelloWorld\"";
        }
        int exitCode = executor.exec(command, envp, dir);
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals("HelloWorld", executor.getOut().trim(), "Standard output should contain the echoed text");
    }

    /* --------------------------------------------------------------
     *  Successful execution – mocked Runtime, runIt returns a fixed value.
     * -------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("successfulExecutionProvider")
//     void testExecWithMockedRuntime(String command, String[] envp, File dir, int mockedRunItResult) throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – mock Runtime and Process, and stub private runIt(...)
//         // -----------------------------------------------------------------
//         Runtime mockedRuntime = mock(Runtime.class);
//         Process mockedProcess = mock(Process.class);
//         // Runtime.getRuntime() -> mockedRuntime
//         PowerMockito.mockStatic(Runtime.class);
//         PowerMockito.when(Runtime.getRuntime()).thenReturn(mockedRuntime);
//         // mockedRuntime.exec(...) -> mockedProcess (any arguments are acceptable)
//         when(mockedRuntime.exec(eq(command), eq(envp), eq(dir))).thenReturn(mockedProcess);
//         // Stub the private runIt method to return the value supplied by the test data
//         Executor spyExecutor = PowerMockito.spy(new Executor());
//         PowerMockito.doReturn(mockedRunItResult).when(spyExecutor, "runIt", any(Process.class));
// 
//         // -----------------------------------------------------------------
//         // Act
//         // -----------------------------------------------------------------
//         int result = spyExecutor.exec(command, envp, dir);
// 
//         // -----------------------------------------------------------------
//         // Assert
//         // -----------------------------------------------------------------
//         assertEquals(mockedRunItResult, result, "exec should return the value supplied by the stubbed runIt method");
//         // Verify that Runtime.exec was indeed called with the expected parameters
//         verify(mockedRuntime).exec(eq(command), eq(envp), eq(dir));
//     }

    /* --------------------------------------------------------------
     *  Exception handling – Runtime.exec throws IOException
     * -------------------------------------------------------------- */
    @Test
    void testExecWhenRuntimeThrowsIOException() throws Exception {
        // Use a command that is guaranteed not to exist; Runtime.exec will throw IOException
        int result = executor.exec("nonexistentcommand_which_does_not_exist_12345", null, null);
        assertEquals(-1, result, "When Runtime.exec throws IOException, exec should return -1");
    }

    /* --------------------------------------------------------------
     *  Exception handling – Runtime.exec throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void testExecWhenCommandIsNull() throws Exception {
        // Pass a null command; exec should handle the NullPointerException and return -1
        int result = executor.exec((String) null, null, null);
        assertEquals(-1, result, "When command is null, exec should return -1");
    }

    /* --------------------------------------------------------------
     *  Exception handling – private runIt throws InterruptedException
     * -------------------------------------------------------------- */
//     @Test
//     void testExecWhenRunItThrowsInterruptedException() throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – mock Runtime to return a dummy Process, then force
//         // runIt to throw InterruptedException via PowerMockito.
//         // -----------------------------------------------------------------
//         Runtime mockedRuntime = mock(Runtime.class);
//         Process dummyProcess = mock(Process.class);
//         PowerMockito.mockStatic(Runtime.class);
//         PowerMockito.when(Runtime.getRuntime()).thenReturn(mockedRuntime);
//         when(mockedRuntime.exec(anyString(), any(), any())).thenReturn(dummyProcess);
//         Executor spyExecutor = PowerMockito.spy(new Executor());
//         PowerMockito.doThrow(new InterruptedException("interrupted")).when(spyExecutor, "runIt", any(Process.class));
// 
//         // -----------------------------------------------------------------
//         // Act
//         // -----------------------------------------------------------------
//         int result = spyExecutor.exec("echo Test", null, null);
// 
//         // -----------------------------------------------------------------
//         // Assert
//         // -----------------------------------------------------------------
//         assertEquals(-1, result, "If runIt throws InterruptedException, exec should catch it and return -1");
//     }

    /* --------------------------------------------------------------
     *  SecurityException handling – Runtime.exec blocked by SecurityManager
     * -------------------------------------------------------------- */
    @Test
    void testExecWhenSecurityManagerBlocksExecution() throws Exception {
        // Install a restrictive SecurityManager that denies exec
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkExec(String cmd) {
                throw new SecurityException("exec not allowed");
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            // Use a real Executor – the SecurityException will be thrown from Runtime.exec
            Executor exec = new Executor();
            int result = exec.exec("echo hello", null, null);
            assertEquals(-1, result, "When SecurityException is thrown, exec should return -1");
        } finally {
            // Restore the original SecurityManager so other tests are not affected
            System.setSecurityManager(original);
        }
    }
}