package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
public class Executor_exec_5_SDUTest {

    @Test
    public void testExec() throws IOException {
        // Determine platform‑specific command to echo an environment variable.
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String[] command;
        if (isWindows) {
            // Windows: cmd /c echo %FOO%
            command = new String[]{"cmd", "/c", "echo", "%FOO%"};
        } else {
            // Unix‑like: sh -c 'echo $FOO'
            command = new String[]{"sh", "-c", "echo $FOO"};
        }

        // Set a custom environment variable.
        String[] env = new String[]{"FOO=bar"};

        // Create a temporary working directory.
        Path tempDir = Files.createTempDirectory("execTest");
        File workDir = tempDir.toFile();

        try {
            Executor executor = new Executor();

            // Execute the command with the custom environment and working directory.
            int exitCode = executor.exec(command, env, workDir);

            // Capture output and error streams.
            String out = executor.getOut() != null ? executor.getOut().trim() : "";
            String err = executor.getError() != null ? executor.getError().trim() : "";

            // Verify that the process succeeded.
            assertEquals("Process should exit with code 0", 0, exitCode);

            // Verify that the environment variable was echoed.
            assertThat("Standard output should contain the value of FOO", out, Matchers.containsString("bar"));

            // Verify that there is no error output.
            assertTrue("Standard error should be empty", err.isEmpty());
        } finally {
            // Clean up the temporary directory.
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
