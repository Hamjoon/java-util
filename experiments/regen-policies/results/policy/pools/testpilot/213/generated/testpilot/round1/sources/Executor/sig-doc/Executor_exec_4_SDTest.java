package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 */
public class Executor_exec_4_SDTest {

    @Test
    public void testExec() {
        // Choose a command that reliably exits with status 0 on any platform.
        String[] cmd;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd.exe to run "exit 0"
            cmd = new String[] { "cmd.exe", "/c", "exit", "0" };
        } else {
            // Unix/Linux/macOS: use sh to run "exit 0"
            cmd = new String[] { "sh", "-c", "exit 0" };
        }

        // No special environment variables – inherit the current environment.
        String[] envp = null;

        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, envp);

        // The exec method should return the process exit code (0) and never -1 for a valid command.
        assertThat("Executor should return a non‑negative exit code", exitCode, Matchers.greaterThanOrEqualTo(0));
        assertEquals("Executor should return exit code 0 for a successful command", 0, exitCode);
    }
}
