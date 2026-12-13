package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SBUTest {

    @Test
    public void testExec() {
        // Choose a command that works on both Windows and Unix-like systems.
        String[] cmd;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd.exe to run the built‑in echo command.
            cmd = new String[]{"cmd", "/c", "echo", "hello"};
        } else {
            // Unix/Linux/macOS: use /bin/sh to run echo.
            cmd = new String[]{"sh", "-c", "echo hello"};
        }

        Executor exec = new Executor();
        int exitCode = exec.exec(cmd, null);

        // The command should succeed.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The standard output should contain the word "hello".
        String out = exec.getOut();
        assertNotNull("Standard output should not be null", out);
        // Trim to ignore trailing newlines that differ between platforms.
        assertTrue("Output should contain 'hello'", out.trim().contains("hello"));

        // There should be no error output for a successful echo.
        String err = exec.getError();
        assertNotNull("Error output should not be null", err);
        assertTrue("Error output should be empty or whitespace only", err.trim().isEmpty());
    }
}
