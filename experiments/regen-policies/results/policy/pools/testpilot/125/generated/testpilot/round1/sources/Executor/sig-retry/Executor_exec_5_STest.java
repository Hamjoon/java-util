package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test runs a simple command that exits with a known status code (5)
 * and verifies that the method returns that exact code.
 */
public class Executor_exec_5_STest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Determine the platform‑specific command that exits with status 5
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        String[] args;

        if (os.contains("win")) {
            // Windows: use cmd.exe to exit with code 5
            command = "cmd";
            args = new String[]{"/c", "exit", "5"};
        } else {
            // Unix/Linux/macOS: use sh to exit with code 5
            command = "sh";
            // The whole script must be a single argument to sh -c
            args = new String[]{"-c", "exit 5"};
        }

        // Use a temporary directory as the working directory (can be null, but we test a real dir)
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        assertTrue("Temporary directory must exist", tempDir.isDirectory());

        // Execute the command via Executor
        Executor executor = new Executor();
        int exitCode = executor.exec(command, args, tempDir);

        // Verify that the exit code matches the expected value (5)
        assertEquals("Executor should return the process exit code", 5, exitCode);
    }
}
