package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test runs a command that is guaranteed to exit with status 0 on the
 * underlying platform (Windows or Unix‑like).  The test asserts that the
 * returned exit code is 0 and that no exception is thrown.
 */
public class Executor_exec_5_STest {

    @Test
    public void testExec() throws Exception {
        // Choose a command that always succeeds.
        // On Unix-like systems "true" exits with 0.
        // On Windows "cmd /c exit 0" does the same.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            command = "cmd /c exit 0";
        } else {
            command = "true";
        }

        // No special environment, use the current working directory.
        String[] envp = null;
        File dir = new File(".");

        // Executor#exec is an instance method, so create an instance first.
        Executor executor = new Executor();

        // Execute the command.
        int exitCode = executor.exec(command, envp, dir);

        // The command should have succeeded, i.e. exit code 0.
        assertEquals("The command should exit with status 0", 0, exitCode);
    }
}
