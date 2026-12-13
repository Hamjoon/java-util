package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test runs a simple OS command that exits with a known status code
 * and verifies that the method returns that exact code.
 */
public class Executor_exec_6_STest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Determine the platform‑specific command that exits with status 42
        String[] cmd;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd /c exit 42
            cmd = new String[] { "cmd", "/c", "exit", "42" };
        } else {
            // Unix/Linux/macOS: use sh -c 'exit 42'
            cmd = new String[] { "sh", "-c", "exit 42" };
        }

        // Use the current working directory as the execution directory.
        File dir = new File(System.getProperty("user.dir"));
        // No special environment variables needed for this test.
        String[] envp = null;

        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, envp, dir);

        // The Executor should return the exact exit status of the command.
        assertEquals("Executor should return the command's exit code", 42, exitCode);
    }
}
