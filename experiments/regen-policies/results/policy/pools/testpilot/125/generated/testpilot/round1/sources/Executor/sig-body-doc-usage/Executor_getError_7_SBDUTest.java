package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_getError_7_SBDUTest {

    @Test
    public void testGetError() {
        Executor exec = new Executor();

        // Build a command that writes a known string to standard error.
        String[] cmd;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd.exe to echo to stderr
            cmd = new String[]{"cmd", "/c", "echo", "error", "1>&2"};
        } else {
            // Unix/Linux/macOS: use sh to echo to stderr
            cmd = new String[]{"sh", "-c", "echo error 1>&2"};
        }

        // Execute the command
        int exitCode = exec.exec(cmd);

        // Retrieve the error output
        String errorOutput = exec.getError();

        // Verify that the command was executed (exit code may be non‑zero on some shells)
        // but more importantly that something was captured in the error stream.
        assertNotNull("Error output should not be null", errorOutput);
        // Trim to avoid platform‑specific line endings
        String trimmed = errorOutput.trim();
        assertThat("Error output should contain the string 'error'", trimmed, Matchers.containsString("error"));
    }
}
