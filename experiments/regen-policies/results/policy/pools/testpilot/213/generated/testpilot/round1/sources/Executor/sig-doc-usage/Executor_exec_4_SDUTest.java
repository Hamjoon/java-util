package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SDUTest {

    @Test
    public void testExec() throws Exception {
        // Determine OS to build a portable command that prints an environment variable
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        String expectedOutput;

        if (os.contains("win")) {
            // Windows: use cmd.exe to echo the variable %FOO%
            cmd = new String[]{"cmd", "/c", "echo", "%FOO%"};
            expectedOutput = "bar";
        } else {
            // Unix/Linux/macOS: use sh to echo the variable $FOO
            cmd = new String[]{"sh", "-c", "echo $FOO"};
            expectedOutput = "bar";
        }

        // Set a custom environment variable FOO=bar
        String[] env = new String[]{"FOO=bar"};

        // Execute the command via Executor
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, env);

        // Verify the process exited successfully
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Verify the standard output contains the expected value (trim to ignore newline)
        String actualOut = executor.getOut().trim();
        assertEquals("Standard output should contain the environment variable value",
                expectedOutput, actualOut);

        // Verify that there is no error output
        String err = executor.getError();
        assertTrue("Error output should be empty", err == null || err.trim().isEmpty());
    }
}
