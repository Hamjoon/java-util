package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SDUTest {

    @Test
    public void testExec() {
        // Arrange – choose a command that prints the value of an environment variable.
        // The command differs between Windows and Unix‑like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: use cmd.exe to echo the variable %FOO%
            cmd = new String[] { "cmd", "/c", "echo", "%FOO%" };
        } else {
            // Unix/Linux/macOS: use sh to echo the variable $FOO
            cmd = new String[] { "sh", "-c", "echo $FOO" };
        }

        // Set a custom environment variable that the command will read.
        String[] env = new String[] { "FOO=hello" };

        // Act – execute the command via Executor.
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, env);

        // Assert – the process should exit with code 0,
        // the standard output should contain the value of the variable,
        // and there should be no error output.
        assertEquals("Process should exit with code 0", 0, exitCode);

        String out = executor.getOut();
        assertNotNull("Standard output should not be null", out);
        // Trim to ignore trailing newline characters.
        assertEquals("Standard output should contain the environment variable value",
                     "hello", out.trim());

        String err = executor.getError();
        assertTrue("Standard error should be empty or whitespace only",
                   err == null || err.trim().isEmpty());
    }
}
