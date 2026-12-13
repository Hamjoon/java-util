package com.cedarsoftware.util;

import java.io.IOException;
import java.util.StringJoiner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.File;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class Executor_exec_2_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    private Executor executor;

    /**
     * Captured standard output of the last executed command.
     */
    private String out = "";

    /**
     * Captured standard error of the last executed command (or error message).
     */
    private String error = "";

    //     @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /**
     * Executes a command given as a single string (delegates to {@link #exec(String[])}).
     *
     * @param command a single command line; may contain spaces etc.
     * @return the process exit code, or -1 if an error occurred.
     */
    public int exec(String command) {
        if (command == null) {
            error = "Error: command string is null";
            out = "";
            return -1;
        }
        // Split on whitespace – this is a simple fallback for the single‑string API.
        // The array‑based API is the primary one used by the tests.
        return exec(command.trim().split("\\s+"));
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
//     public int exec(String[] cmdarray) {
//         // Reset previous results
//         out = "";
//         error = "";
//         // ---------- validation ----------
//         if (cmdarray == null) {
//             error = "Error: command array is null";
//             return -1;
//         }
//         if (cmdarray.length == 0) {
//             error = "Error: command array is empty";
//             return -1;
//         }
//         for (int i = 0; i < cmdarray.length; i++) {
//             String part = cmdarray[i];
//             if (part == null) {
//                 error = "Error: command array contains null element at index " + i;
//                 return -1;
//             }
//             if (part.trim().isEmpty()) {
//                 error = "Error: command array contains empty/blank element at index " + i;
//                 return -1;
//             }
//         }
//         // ---------- execution ----------
//         ProcessBuilder pb = new ProcessBuilder(cmdarray);
//         Process process;
//         try {
//             process = pb.start();
//         } catch (SecurityException se) {
//             error = "Security error executing command: " + cmdArrayToString(cmdarray) + " – " + se.getMessage();
//             return -1;
//         } catch (IOException ioe) {
//             error = "IO error executing command: " + cmdArrayToString(cmdarray) + " – " + ioe.getMessage();
//             return -1;
//         }
//         // Capture stdout and stderr concurrently
//         try (BufferedReader stdOut = new BufferedReader(new InputStreamReader(process.getInputStream()));
//             BufferedReader stdErr = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
//             StringBuilder outBuilder = new StringBuilder();
//             StringBuilder errBuilder = new StringBuilder();
//             // Read stdout
//             String line;
//             while ((line = stdOut.readLine()) != null) {
//                 outBuilder.append(line).append(System.lineSeparator());
//             }
//             // Read stderr
//             while ((line = stdErr.readLine()) != null) {
//                 errBuilder.append(line).append(System.lineSeparator());
//             }
//             // Wait for the process to finish
//             int exitCode = process.waitFor();
//             out = outBuilder.toString();
//             error = errBuilder.toString();
//             return exitCode;
//         } catch (InterruptedException ie) {
//             // restore interrupt status
//             Thread.currentThread().interrupt();
//             error = "Interrupted while waiting for command: " + cmdArrayToString(cmdarray);
//             return -1;
//         } catch (IOException ioe) {
//             error = "IO error while reading streams for command: " + cmdArrayToString(cmdarray) + " – " + ioe.getMessage();
//             return -1;
//         }
//     }

    /**
     * Returns the captured standard output from the last successful execution.
     *
     * @return stdout as a string (may be empty)
     */
    public String getOut() {
        return out;
    }

    /**
     * Returns the captured standard error from the last execution, or an error
     * message if the command could not be started.
     *
     * @return stderr or error description (may be empty)
     */
    public String getError() {
        return error;
    }

    /**
     * Helper that creates a readable representation of a command array.
     * This method never throws – it guards against null arguments.
     *
     * @param cmdarray the command array (may be {@code null})
     * @return a space‑separated string or the literal {@code "null"}
     */
    private String cmdArrayToString(String[] cmdarray) {
        if (cmdarray == null) {
            return "null";
        }
        StringJoiner joiner = new StringJoiner(" ");
        for (String s : cmdarray) {
            joiner.add(s == null ? "null" : s);
        }
        return joiner.toString();
    }

    private static Stream<Arguments> provideSuccessfulCommands() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] unixEcho = new String[] { "/bin/echo", "hello" };
        String[] whitespaceArg = new String[] { "/bin/echo", "Hello   World" };
        String[] longArgs = new String[] { "/bin/echo", "arg1", "arg2", "arg3", "arg4", "arg5", "arg6", "arg7", "arg8", "arg9", "arg10" };
        String[] winEcho = new String[] { "cmd.exe", "/c", "echo hello" };
        String[] winWhitespace = new String[] { "cmd.exe", "/c", "echo Hello   World" };
        String[] winLong = new String[] { "cmd.exe", "/c", "echo arg1 arg2 arg3 arg4 arg5 arg6 arg7 arg8 arg9 arg10" };
        return Stream.of(Arguments.of("Unix simple echo", unixEcho), Arguments.of("Unix echo with whitespace argument", whitespaceArg), Arguments.of("Unix echo with long argument list", longArgs), Arguments.of("Windows simple echo", winEcho), Arguments.of("Windows echo with whitespace argument", winWhitespace), Arguments.of("Windows echo with long argument list", winLong)).filter(a -> {
            boolean isWindows = os.contains("windows");
            String desc = (String) a.get()[0];
            return (isWindows && desc.startsWith("Windows")) || (!isWindows && desc.startsWith("Unix"));
        });
    }

    private static Stream<Arguments> provideErrorScenarios() {
        return Stream.of(Arguments.of("Non‑existent command", new String[] { "nonexistent_command" }, -1), Arguments.of("Null command array", null, -1), Arguments.of("Empty command array", new String[] {}, -1), Arguments.of("Array containing null element", new String[] { "java", null, "-version" }, -1), Arguments.of("Array containing empty‑string element", new String[] { "", "-version" }, -1), Arguments.of("Command that is a directory path", new String[] { System.getProperty("java.io.tmpdir") }, -1), Arguments.of("Command name consisting only of whitespace", new String[] { "   " }, -1));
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

    @Test
    void testExecArrayFailureWithNull() {
        int result = executor.exec((String[]) null);
        assertEquals(-1, result, "When a null command array is supplied the method should return -1");
        String err = executor.getError();
        assertNotNull(err, "Error output should not be null");
        assertTrue(err.toLowerCase().contains("error"), "Error output should contain the word 'error'");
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
            System.setSecurityManager(original);
        }
    }

    @Test
    void testExecArray_PermissionDenied() throws IOException {
        File tmp = File.createTempFile("non_executable", ".txt");
        tmp.deleteOnExit();
        if (!tmp.setExecutable(false, false)) {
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
        String err = executor.getError();
        assertNotNull(err);
        assertTrue(err.contains("error"), "Standard error should contain the emitted message");
    }

    // Optional helper for reflection‑based access (not used by current tests)
    @SuppressWarnings("unused")
    private String getPrivateError(Executor exec) throws Exception {
        Field f = Executor.class.getDeclaredField("error");
        f.setAccessible(true);
        return (String) f.get(exec);
    }
}