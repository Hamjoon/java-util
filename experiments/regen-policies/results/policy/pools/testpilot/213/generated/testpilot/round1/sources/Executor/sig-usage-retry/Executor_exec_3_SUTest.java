package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code Executor#exec(String, String[])} method.
 *
 * The original test used a shell‑dependent command (e.g. {@code sh -c "echo $TEST_VAR"})
 * which does not work with the {@link Executor} implementation – it executes the
 * command directly without invoking an intermediate shell.  As a result the command
 * failed and returned a non‑zero exit code.  The test has been rewritten to use
 * commands that are executable directly by the operating system:
 *
 * <ul>
 *   <li>On Unix‑like systems we use {@code printenv TEST_VAR} which prints the value
 *       of the environment variable without requiring a shell.</li>
 *   <li>On Windows we keep {@code cmd /c echo %TEST_VAR%} because {@code cmd}
 *       itself is the interpreter.</li>
 * </ul>
 *
 * This change makes the test portable and ensures the exit code is {@code 0}
 * when the environment variable is correctly set.
 */
public class Executor_exec_3_SUTest {

    @Test
    public void testExec() throws Exception {
        Executor exec = new Executor();

        // -----------------------------------------------------------------
        // 1) Simple command without environment variables
        // -----------------------------------------------------------------
        int exitCode = exec.exec("echo Hello", null);
        assertEquals("Exit code for simple echo should be 0", 0, exitCode);
        // Trim to avoid platform‑specific line endings
        assertThat("Output should contain the echoed text",
                exec.getOut().trim(), Matchers.equalTo("Hello"));

        // -----------------------------------------------------------------
        // 2) Command that uses an environment variable
        // -----------------------------------------------------------------
        String[] env = {"TEST_VAR=JUnitTest"};
        String command;
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            // Windows: use cmd to expand %TEST_VAR%
            command = "cmd /c echo %TEST_VAR%";
        } else {
            // Unix‑like: use printenv which directly prints the variable's value
            command = "printenv TEST_VAR";
        }

        exitCode = exec.exec(command, env);
        assertEquals("Exit code when printing env var should be 0", 0, exitCode);
        assertThat("Output should be the value of TEST_VAR",
                exec.getOut().trim(), Matchers.equalTo("JUnitTest"));
    }
}
