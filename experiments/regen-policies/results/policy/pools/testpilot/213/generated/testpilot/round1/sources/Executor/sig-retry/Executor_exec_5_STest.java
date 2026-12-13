package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test runs a simple command that exits with a known status code
 * and verifies that the returned value matches that status.
 */
public class Executor_exec_5_STest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Create a temporary working directory – the command does not need any files,
        // but we want to verify that the method correctly forwards the directory argument.
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "ExecutorExecTest_" + System.nanoTime());
        assertTrue("Failed to create temporary directory", tempDir.mkdir());

        try {
            // Determine a platform‑specific command that exits with status code 5.
            // On Windows we can use: cmd /c exit 5
            // On Unix-like systems we can use: sh -c "exit 5"
            String command;
            String[] envp = null; // use the current environment
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                command = "cmd /c exit 5";
            } else {
                command = "sh -c \"exit 5\"";
            }

            // Executor is not a static utility class – create an instance.
            Executor executor = new Executor();

            // Execute the command via the Executor under test.
            int exitCode = executor.exec(command, envp, tempDir);

            // Verify that the exit code matches the expected value (5).
            assertThat("Executor should return the process exit code",
                    exitCode, Matchers.is(5));
        } finally {
            // Clean up the temporary directory.
            if (!tempDir.delete()) {
                // If deletion fails, schedule it for deletion on JVM exit.
                tempDir.deleteOnExit();
            }
        }
    }
}
