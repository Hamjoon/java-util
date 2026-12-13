package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SUTest {

    @Test
    public void testExec() throws Exception {
        // Arrange: build a simple command that works on both Windows and Unix-like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: use the built‑in cmd.exe to echo a string.
            cmd = new String[] { "cmd", "/c", "echo", "hello" };
        } else {
            // Unix/Linux/macOS: use /bin/sh to echo a string.
            cmd = new String[] { "sh", "-c", "echo hello" };
        }

        Executor exec = new Executor();

        // Act: execute the command.
        int exitCode = exec.exec(cmd);
        String out = exec.getOut();
        String err = exec.getError();

        // Assert: the command should succeed, produce the expected output and no error output.
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertNotNull("Standard output should not be null", out);
        assertTrue("Standard output should contain the word 'hello'",
                out.trim().equals("hello"));
        assertTrue("Standard error should be empty or whitespace only", err == null || err.trim().isEmpty());
    }
}
