package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Executor_getError_7_SBUTest {

    @Test
    public void testGetError() {
        // Choose a command that writes a known string to standard error on both Windows and Unix-like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String[] command;
        if (os.contains("win")) {
            // Windows: use cmd to echo to stderr
            command = new String[]{"cmd", "/c", "echo err 1>&2"};
        } else {
            // Unix/Linux/macOS: use sh to echo to stderr
            command = new String[]{"sh", "-c", "echo err 1>&2"};
        }

        Executor exec = new Executor();
        int exitCode = exec.exec(command);

        // The command should succeed (exit code 0) but produce output on stderr.
        assertEquals("Process should exit with code 0", 0, exitCode);

        String error = exec.getError();
        assertNotNull("Error output should not be null", error);
        // The error string may contain a trailing newline; we just check that it contains the expected token.
        assertThat("Error output should contain the string 'err'", error, containsString("err"));

        // Standard output should be empty for these commands.
        String out = exec.getOut();
        assertTrue("Standard output should be empty", out == null || out.isEmpty());
    }
}
