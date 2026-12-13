package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_SUTest {

    @Test
    public void testGetOut() {
        // Determine platform‑specific command that reliably writes "Hello" to stdout
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: use cmd.exe to run the built‑in echo command
            cmd = new String[] { "cmd.exe", "/c", "echo", "Hello" };
        } else {
            // Unix‑like: use /bin/sh to run echo
            cmd = new String[] { "/bin/sh", "-c", "echo Hello" };
        }

        Executor exec = new Executor();
        int exitCode = exec.exec(cmd);
        // The command should succeed
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Retrieve the captured standard output
        String out = exec.getOut();

        // The output may contain a trailing newline – trim it for comparison
        assertNotNull("Output should not be null", out);
        assertEquals("Output should be exactly 'Hello'", "Hello", out.trim());

        // Ensure that error stream is empty for a successful echo
        String err = exec.getError();
        assertNotNull("Error stream should not be null", err);
        assertTrue("Error stream should be empty for successful command", err.isEmpty());
    }
}
