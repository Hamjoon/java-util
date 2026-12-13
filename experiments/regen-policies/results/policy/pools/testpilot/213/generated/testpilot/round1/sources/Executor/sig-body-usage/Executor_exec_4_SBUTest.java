package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 * The test runs a harmless command that works on the current OS and
 * verifies that the exit code, standard output and environment handling
 * behave as expected.
 */
public class Executor_exec_4_SBUTest {

    @Test
    public void testExec() throws Exception {
        // Determine platform‑specific command to echo a literal string.
        String os = System.getProperty("os.name").toLowerCase();
        String[] echoCmd;
        String[] echoEnvCmd;
        if (os.contains("win")) {
            // Windows: use cmd /c echo hello
            echoCmd = new String[]{"cmd", "/c", "echo", "hello"};
            // Windows: echo the value of %FOO%
            echoEnvCmd = new String[]{"cmd", "/c", "echo", "%FOO%"};
        } else {
            // Unix‑like: use sh -c 'echo hello'
            echoCmd = new String[]{"sh", "-c", "echo hello"};
            // Unix‑like: echo the value of $FOO
            echoEnvCmd = new String[]{"sh", "-c", "echo $FOO"};
        }

        // -----------------------------------------------------------------
        // 1. Simple execution without custom environment
        // -----------------------------------------------------------------
        Executor execSimple = new Executor();
        int exitSimple = execSimple.exec(echoCmd, null);
        assertEquals("Process should exit with code 0", 0, exitSimple);
        String outSimple = execSimple.getOut();
        assertNotNull("Standard output should not be null", outSimple);
        assertThat("Output should be exactly 'hello'", outSimple.trim(), Matchers.equalTo("hello"));

        // -----------------------------------------------------------------
        // 2. Execution with a custom environment variable
        // -----------------------------------------------------------------
        String[] env = {"FOO=BAR"};
        Executor execEnv = new Executor();
        int exitEnv = execEnv.exec(echoEnvCmd, env);
        assertEquals("Process with env should exit with code 0", 0, exitEnv);
        String outEnv = execEnv.getOut();
        assertNotNull("Standard output with env should not be null", outEnv);
        assertThat("Output should reflect the environment variable", outEnv.trim(), Matchers.equalTo("BAR"));
    }
}
