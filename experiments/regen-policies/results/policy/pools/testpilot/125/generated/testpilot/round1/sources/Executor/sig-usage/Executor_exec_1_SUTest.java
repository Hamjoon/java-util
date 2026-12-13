package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SUTest {

    @Test
    public void testExec() throws Exception {
        // Choose a command that works on both Unix-like and Windows platforms.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd /c echo hello
            command = "cmd /c echo hello";
        } else {
            // Unix/Linux/macOS: use echo hello
            command = "echo hello";
        }

        Executor exec = new Executor();
        int exitCode = exec.exec(command);

        // Verify that the process exited successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Verify that the standard output contains the expected text.
        String out = exec.getOut();
        assertNotNull("Standard output should not be null", out);
        // Trim to avoid platform‑specific line‑ending differences.
        assertTrue("Output should contain 'hello'", out.trim().contains("hello"));

        // Errors should be empty for a successful command.
        String err = exec.getError();
        assertNotNull("Error output should not be null", err);
        assertTrue("Error output should be empty or whitespace only", err.trim().isEmpty());
    }
}
