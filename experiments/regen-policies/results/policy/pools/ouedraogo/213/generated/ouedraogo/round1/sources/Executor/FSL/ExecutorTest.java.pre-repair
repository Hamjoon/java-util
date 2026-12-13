package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * The tests cover:
 * <ul>
 *   <li>All overloads of {@code exec(...)} – success paths and failure paths.</li>
 *   <li>Correct capture of stdout and stderr.</li>
 *   <li>Environment‑variable handling.</li>
 *   <li>Working‑directory handling.</li>
 *   <li>Private helper {@code cmdArrayToString(...)} via reflection.</li>
 * </ul>
 *
 * The suite is written to run on both Unix‑like systems and Windows.
 */
public class ExecutorTest {

    private Executor executor;
    private boolean isWindows;

    @Before
    public void setUp() {
        executor = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("win");
    }

    /**
     * Helper that builds a platform‑appropriate command that prints a given string to stdout.
     */
    private String buildEchoCommand(String text) {
        if (isWindows) {
            // Windows needs the command interpreter.
            return "cmd /c echo " + text;
        } else {
            return "echo " + text;
        }
    }

    /**
     * Helper that builds a platform‑appropriate command array that prints a given string to stdout.
     */
    private String[] buildEchoCommandArray(String text) {
        if (isWindows) {
            return new String[] { "cmd", "/c", "echo", text };
        } else {
            return new String[] { "sh", "-c", "echo " + text };
        }
    }

    /**
     * Helper that builds a command (string) which prints the value of an environment variable.
     */
    private String buildEnvPrintCommand(String varName) {
        if (isWindows) {
            return "cmd /c echo %" + varName + "%";
        } else {
            return "sh -c 'echo $" + varName + "'";
        }
    }

    /**
     * Helper that builds a command array which prints the value of an environment variable.
     */
    private String[] buildEnvPrintCommandArray(String varName) {
        if (isWindows) {
            return new String[] { "cmd", "/c", "echo", "%" + varName + "%" };
        } else {
            return new String[] { "sh", "-c", "echo $" + varName };
        }
    }

    /**
     * Helper that builds a command (string) which prints the current working directory.
     */
    private String buildPwdCommand() {
        if (isWindows) {
            return "cmd /c cd";
        } else {
            return "pwd";
        }
    }

    /**
     * Helper that builds a command array which prints the current working directory.
     */
    private String[] buildPwdCommandArray() {
        if (isWindows) {
            return new String[] { "cmd", "/c", "cd" };
        } else {
            return new String[] { "sh", "-c", "pwd" };
        }
    }

    /**
     * Normalises line endings for comparison (CRLF → LF).
     */
    private String normalise(String s) {
        return s == null ? null : s.replace("\r\n", "\n").trim();
    }

    @Test
    public void testExecNullCommandReturnsMinusOneAndLeavesOutputsNull() {
        int rc = executor.exec((String) null);
        assertEquals(-1, rc);
        assertNull("stdout should be null when exec fails before runIt", executor.getOut());
        assertNull("stderr should be null when exec fails before runIt", executor.getError());
    }

    @Test
    public void testExecStringSuccessCapturesStdOut() {
        String expected = "hello world";
        int rc = executor.exec(buildEchoCommand(expected));
        assertThat("Process should exit with 0 (or positive) status", rc, anyOf(is(0), greaterThanOrEqualTo(0)));
        assertThat("Stdout should contain the echoed text", normalise(executor.getOut()), containsString(expected));
        // stderr is expected to be empty for a simple echo.
        assertThat("Stderr should be empty or null", normalise(executor.getError()), anyOf(isEmptyOrNullString()));
    }

    @Test
    public void testExecStringArraySuccessCapturesStdOut() {
        String expected = "array test";
        int rc = executor.exec(buildEchoCommandArray(expected));
        assertThat(rc, anyOf(is(0), greaterThanOrEqualTo(0)));
        assertThat(normalise(executor.getOut()), containsString(expected));
        assertThat(normalise(executor.getError()), anyOf(isEmptyOrNullString()));
    }

    @Test
    public void testExecWithEnvironmentVariable() {
        String varName = "EXECUTOR_TEST_VAR";
        String varValue = "value123";
        String[] env = new String[] { varName + "=" + varValue };
        String command = buildEnvPrintCommand(varName);
        int rc = executor.exec(command, env);
        assertThat(rc, anyOf(is(0), greaterThanOrEqualTo(0)));
        assertThat(normalise(executor.getOut()), equalTo(varValue));
        assertThat(normalise(executor.getError()), anyOf(isEmptyOrNullString()));
    }

    @Test
    public void testExecArrayWithEnvironmentVariableAndWorkingDirectory() throws IOException {
        // Create a temporary directory and verify that the command sees it as its cwd.
        File tempDir = File.createTempFile("execTest", "");
        tempDir.delete();
        assertTrue(tempDir.mkdir());

        try {
            String[] env = new String[] { "IGNORE=ignore" }; // env not used for this test
            String[] cmd = buildPwdCommandArray();
            int rc = executor.exec(cmd, env, tempDir);
            assertThat(rc, anyOf(is(0), greaterThanOrEqualTo(0)));
            String out = normalise(executor.getOut());
            // On Windows the command returns the path with backslashes; normalise both sides.
            String expected = tempDir.getAbsolutePath().replace('\\', '/');
            String actual = out.replace('\\', '/');
            assertEquals("The command should report the supplied working directory", expected, actual);
            assertThat(normalise(executor.getError()), anyOf(isEmptyOrNullString()));
        } finally {
            // Cleanup
            tempDir.delete();
        }
    }

    @Test
    public void testExecStringArrayWithEnvAndDir() throws IOException {
        // Combine env variable printing with explicit working directory.
        String varName = "EXECUTOR_DIR_VAR";
        String varValue = "dirValue";
        String[] env = new String[] { varName + "=" + varValue };

        File tempDir = File.createTempFile("execTestDir", "");
        tempDir.delete();
        assertTrue(tempDir.mkdir());

        try {
            String[] cmd = buildEnvPrintCommandArray(varName);
            int rc = executor.exec(cmd, env, tempDir);
            assertThat(rc, anyOf(is(0), greaterThanOrEqualTo(0)));
            assertEquals("Stdout should be the value of the environment variable",
                    varValue, normalise(executor.getOut()));
            assertThat(normalise(executor.getError()), anyOf(isEmptyOrNullString()));
        } finally {
            tempDir.delete();
        }
    }

    @Test
    public void testCmdArrayToStringViaReflection() throws Exception {
        // Use reflection to access the private helper.
        Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);
        String[] sample = new String[] { "one", "two", "three" };
        String result = (String) m.invoke(executor, (Object) sample);
        assertEquals("one two three ", result);
    }

    @Test
    public void testExecStringWithInvalidCommandReturnsMinusOne() {
        // Use a surely invalid command name.
        String bogus = "this_command_does_not_exist_12345";
        int rc = executor.exec(bogus);
        assertEquals(-1, rc);
        // When the exec fails, the Executor does not set output fields.
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecArrayWithInvalidCommandReturnsMinusOne() {
        String[] bogus = new String[] { "this_command_does_not_exist_12345" };
        int rc = executor.exec(bogus);
        assertEquals(-1, rc);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }
}
