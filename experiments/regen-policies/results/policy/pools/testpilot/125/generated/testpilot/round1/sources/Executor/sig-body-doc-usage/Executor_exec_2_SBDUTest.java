package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // ---------- 1. Valid command should return 0 (or a non‑negative exit code) ----------
        String[] validCmd;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use the built‑in cmd.exe to echo a string
            validCmd = new String[] { "cmd", "/c", "echo", "hello" };
        } else {
            // Unix‑like: use the echo command directly
            validCmd = new String[] { "echo", "hello" };
        }

        int exitCode = exec.exec(validCmd);
        // Most OSes return 0 for a successful command; some may return a positive value,
        // but it should never be negative for a successful execution.
        assertTrue("Expected non‑negative exit code for a valid command, got " + exitCode,
                exitCode >= 0);

        // The output should contain the echoed text (trimmed to avoid newline differences)
        String out = exec.getOut();
        assertNotNull("Output should not be null for a valid command", out);
        assertTrue("Output should contain the echoed string",
                out.trim().contains("hello"));

        // ---------- 2. Invalid command should return -1 ----------
        String[] invalidCmd = new String[] { "this_command_does_not_exist_12345" };
        int badExit = exec.exec(invalidCmd);
        assertEquals("Expected -1 exit code when command cannot be started", -1, badExit);
    }
}
