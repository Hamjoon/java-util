package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Executor_exec_2_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    private static Stream<Arguments> provideSuccessfulCommands() {
        String os = System.getProperty("os.name").toLowerCase();
        // Simple echo (Unix)
        String[] unixEcho = new String[] { "/bin/echo", "hello" };
        // Echo with whitespace inside argument (Unix)
        String[] whitespaceArg = new String[] { "/bin/echo", "Hello   World" };
        // Long argument list (Unix)
        String[] longArgs = new String[] { "/bin/echo", "arg1", "arg2", "arg3", "arg4", "arg5", "arg6", "arg7", "arg8", "arg9", "arg10" };
        // Windows equivalents (when running on Windows)
        String[] winEcho = new String[] { "cmd.exe", "/c", "echo hello" };
        String[] winWhitespace = new String[] { "cmd.exe", "/c", "echo Hello   World" };
        String[] winLong = new String[] { "cmd.exe", "/c", "echo arg1 arg2 arg3 arg4 arg5 arg6 arg7 arg8 arg9 arg10" };
        return Stream.of(Arguments.of("Unix simple echo", unixEcho), Arguments.of("Unix echo with whitespace argument", whitespaceArg), Arguments.of("Unix echo with long argument list", longArgs), Arguments.of("Windows simple echo", winEcho), Arguments.of("Windows echo with whitespace argument", winWhitespace), Arguments.of("Windows echo with long argument list", winLong)).filter(a -> {
            // Filter out commands that do not exist on the current OS.
            boolean isWindows = os.contains("windows");
            String desc = (String) a.get()[0];
            return (isWindows && desc.startsWith("Windows")) || (!isWindows && desc.startsWith("Unix"));
        });
    }

    private static Stream<Arguments> provideErrorScenarios() {
        return Stream.of(Arguments.of("Non‑existent command", new String[] { "nonexistent_command" }, -1), Arguments.of("Null command array", null, -1), Arguments.of("Empty command array", new String[] {}, -1), Arguments.of("Array containing null element", new String[] { "java", null, "-version" }, -1), Arguments.of("Array containing empty‑string element", new String[] { "", "-version" }, -1), Arguments.of("Command that is a directory path", new String[] { System.getProperty("java.io.tmpdir") }, -1), Arguments.of("Command name consisting only of whitespace", new String[] { "   " }, -1));
    }

    /**
     * Verifies that {@code exec(String[])} correctly runs a simple command and captures its
     * standard output.
     */
    @Test
    void testExecArraySuccess() {
        String os = System.getProperty("os.name").toLowerCase();
        // Build a command array that works on the current OS.
        String[] cmd;
        if (os.contains("windows")) {
            // Windows needs to invoke the command interpreter.
            cmd = new String[] { "cmd.exe", "/c", ECHO_THIS_IS_HANDY };
        } else {
            // Unix‑like systems can execute the command directly.
            cmd = new String[] { "sh", "-c", ECHO_THIS_IS_HANDY };
        }
        int exitCode = executor.exec(cmd);
        // The command should succeed (exit code 0) and the output should match.
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "Standard output should contain the echoed string");
    }

    /**
     * Verifies that a {@code null} command array triggers the error handling path,
     * returning {@code -1} and populating the error message.
     */
    @Test
    void testExecArrayFailureWithNull() {
        // Cast null to String[] to disambiguate between exec(String) and exec(String[])
        int result = executor.exec((String[]) null);
        // The method catches the exception and returns -1.
        assertEquals(-1, result, "When a null command array is supplied the method should return -1");
        // The error message should contain the word "Error" and the string representation of the array.
        String err = executor.getError();
        assertNotNull(err, "Error output should not be null");
        assertTrue(err.toLowerCase().contains("error"), "Error output should contain the word 'error'");
    }

    @Test
    void testExecArraySuccess_Echo() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("windows")) {
            cmd = new String[] { "cmd.exe", "/c", ECHO_THIS_IS_HANDY };
        } else {
            cmd = new String[] { "sh", "-c", ECHO_THIS_IS_HANDY };
        }
        int exitCode = executor.exec(cmd);
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "Standard output should contain the echoed string");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessfulCommands")
    void testExecArraySuccess_Various(String description, String[] cmd) {
        int exitCode = executor.exec(cmd);
        assertEquals(0, exitCode, description + " – expected exit code 0");
    }

    @Test
    void testExecArray_NonZeroExit_UnixFalse() {
        assumeTrue(!System.getProperty("os.name").toLowerCase().contains("windows"), "Test applicable only on Unix‑like platforms");
        String[] cmd = new String[] { "/bin/false" };
        int exitCode = executor.exec(cmd);
        assertNotEquals(0, exitCode, "Process should return a non‑zero exit code");
        assertTrue(exitCode != -1, "Non‑zero exit should not be mapped to -1");
    }

    @Test
    void testExecArray_NonZeroExit_Windows() {
        assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Test applicable only on Windows");
        String[] cmd = new String[] { "cmd.exe", "/c", "exit", "5" };
        int exitCode = executor.exec(cmd);
        assertEquals(5, exitCode, "Process should return the explicit exit code 5");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideErrorScenarios")
    void testExecArray_ErrorScenarios(String description, String[] cmd, int expected) {
        int result = executor.exec(cmd);
        assertEquals(expected, result, description + " – exec should return " + expected);
        if (expected == -1) {
            String err = executor.getError();
            assertNotNull(err, description + " – error message should be populated");
            assertTrue(err.toLowerCase().contains("error") || err.toLowerCase().contains("exception"), description + " – error output should mention the problem");
        }
    }

    @Test
    void testExecArray_SecurityExceptionHandling() {
        // Install a SecurityManager that denies exec.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkExec(String cmd) {
                throw new SecurityException("exec denied");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        });
        try {
            String[] cmd = new String[] { "java", "-version" };
            int result = executor.exec(cmd);
            assertEquals(-1, result, "When SecurityManager blocks exec, method should return -1");
            String err = executor.getError();
            assertNotNull(err);
            assertTrue(err.toLowerCase().contains("error") || err.toLowerCase().contains("security"), "Error output should mention security problem");
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    void testExecArray_PermissionDenied() throws IOException {
        // Create a regular file without execute permission.
        File tmp = File.createTempFile("non_executable", ".txt");
        tmp.deleteOnExit();
        // Ensure the file is not executable.
        if (!tmp.setExecutable(false, false)) {
            // If we cannot clear the executable flag, skip the test.
            assumeTrue(false, "Unable to clear executable flag on temporary file");
        }
        String[] cmd = new String[] { tmp.getAbsolutePath() };
        int result = executor.exec(cmd);
        assertEquals(-1, result, "Executing a non‑executable file should return -1");
        String err = executor.getError();
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("error") || err.toLowerCase().contains("permission"), "Error output should mention permission problem");
    }

    @Test
    void testExecArray_StdErrButZeroExit() {
        assumeTrue(!System.getProperty("os.name").toLowerCase().contains("windows"), "Test uses /bin/sh, applicable only on Unix‑like platforms");
        String[] cmd = new String[] { "/bin/sh", "-c", "echo error >&2; exit 0" };
        int result = executor.exec(cmd);
        assertEquals(0, result, "Process exits with 0 even though it writes to stderr");
        // The error stream should contain the word "error".
        String err = executor.getError();
        assertNotNull(err);
        assertTrue(err.contains("error"), "Standard error should contain the emitted message");
    }

    /**
     * Utility to retrieve the private error field via reflection when the public
     * {@code getError()} method is not reliable (some implementations may return
     * {@code null} until the process finishes). This method is not used directly in
     * the current tests but demonstrates how reflection could be employed if needed.
     */
    @SuppressWarnings("unused")
    private String getPrivateError(Executor exec) throws Exception {
        Field f = Executor.class.getDeclaredField("error");
        f.setAccessible(true);
        return (String) f.get(exec);
    }
}
