package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests the {@code Executor#exec(String, String[], File)} method.
 */
public class Executor_exec_5_SDUTest {

    @Test
    public void testExec() {
        // Arrange
        Executor exec = new Executor();
        String[] env = new String[] { "VAR=TESTVALUE" };
        String os = System.getProperty("os.name").toLowerCase();

        // Build a command that prints the value of VAR.
        // On Windows we need to invoke cmd.exe, on Unix-like systems we use /bin/sh.
        String command;
        if (os.contains("win")) {
            // cmd.exe expands %VAR% to the environment variable value.
            command = "cmd.exe /c echo %VAR%";
        } else {
            // /bin/sh expands $VAR to the environment variable value.
            command = "/bin/sh -c echo $VAR";
        }

        // Act
        int exitCode = exec.exec(command, env, null);
        String out = exec.getOut().trim();
        String err = exec.getError().trim();

        // Assert
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertEquals("Output should be the value of VAR", "TESTVALUE", out);
        assertTrue("Error stream should be empty", err.isEmpty());
    }
}
