package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code Executor#exec(String, String[])} method.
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
            // Windows uses %VAR% syntax and needs cmd /c
            command = "cmd /c echo %TEST_VAR%";
        } else {
            // Unix‑like shells use $VAR syntax; we invoke via sh -c
            command = "sh -c \"echo $TEST_VAR\"";
        }

        exitCode = exec.exec(command, env);
        assertEquals("Exit code when printing env var should be 0", 0, exitCode);
        assertThat("Output should be the value of TEST_VAR",
                exec.getOut().trim(), Matchers.equalTo("JUnitTest"));
    }
}
