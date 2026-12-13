package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SDUTest {

    @Test
    public void testExec() throws IOException {
        // Determine platform‑specific command that prints the value of an environment variable.
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        String expected = "hello";
        if (os.contains("win")) {
            // Windows: cmd /c echo %MYVAR%
            cmd = new String[]{"cmd", "/c", "echo", "%MYVAR%"};
        } else {
            // Unix/Linux/macOS: sh -c 'echo $MYVAR'
            cmd = new String[]{"sh", "-c", "echo $MYVAR"};
        }

        // Set a custom environment variable.
        String[] env = new String[]{"MYVAR=" + expected};

        // Use a temporary working directory.
        Path tempDir = Files.createTempDirectory("executor-test-");
        File workDir = tempDir.toFile();

        try {
            Executor exec = new Executor();

            // Execute the command.
            int exitCode = exec.exec(cmd, env, workDir);

            // Verify the process succeeded.
            assertEquals("Process should exit with code 0", 0, exitCode);

            // Verify the output contains the expected environment variable value.
            String out = exec.getOut();
            assertNotNull("Output should not be null", out);
            assertThat("Output should contain the environment variable value", out, containsString(expected));

            // Verify that no error output was produced.
            String err = exec.getError();
            assertTrue("Error stream should be empty", err == null || err.isEmpty());
        } finally {
            // Clean up the temporary directory.
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
