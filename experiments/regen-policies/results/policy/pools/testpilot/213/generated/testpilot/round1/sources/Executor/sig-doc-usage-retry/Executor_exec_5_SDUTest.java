package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests the {@code Executor#exec(String[], String[], File)} method.
 * <p>
 * The original test used {@code exec.exec(String, String[], File)} with a single
 * command line string.  That overload forwards the string directly to
 * {@link Runtime#exec(String, String[], File)} which does **not** invoke a shell,
 * so environment‑variable expansion (e.g. {@code %VAR%} or {@code $VAR}) never
 * occurs.  As a result the process produced no output and the test failed.
 * <p>
 * This fixed version builds a command array that explicitly invokes the
 * platform‑specific shell ( {@code cmd.exe} on Windows, {@code /bin/sh} on
 * Unix‑like systems) and passes that array to the {@code exec(String[], …)} overload,
 * ensuring the variable is expanded by the shell.
 */
public class Executor_exec_5_SDUTest {

    @Test
    public void testExec() {
        // Arrange
        Executor exec = new Executor();
        String[] env = new String[] { "VAR=TESTVALUE" };
        String os = System.getProperty("os.name").toLowerCase();

        // Build a command array that prints the value of VAR.
        // On Windows we need to invoke cmd.exe, on Unix-like systems we use /bin/sh.
        String[] command;
        if (os.contains("win")) {
            // cmd.exe expands %VAR% to the environment variable value.
            command = new String[] { "cmd.exe", "/c", "echo", "%VAR%" };
        } else {
            // /bin/sh expands $VAR to the environment variable value.
            command = new String[] { "/bin/sh", "-c", "echo $VAR" };
        }

        // Act
        // Use the overload that accepts a command array so the shell performs expansion.
        int exitCode = exec.exec(command, env, null);
        String out = exec.getOut().trim();
        String err = exec.getError().trim();

        // Assert
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertEquals("Output should be the value of VAR", "TESTVALUE", out);
        assertTrue("Error stream should be empty", err.isEmpty());
    }
}
