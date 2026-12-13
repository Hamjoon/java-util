package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 *
 * The test runs a harmless command (java -version) in a temporary working directory,
 * supplies a dummy environment variable and verifies that:
 * <ul>
 *   <li>The process exits with code 0.</li>
 *   <li>The command's output (which for java -version is written to stderr) contains the expected version string.</li>
 *   <li>No unexpected output appears on stdout.</li>
 * </ul>
 *
 * The test is deliberately simple and platform‑independent – it does not rely on
 * shell‑specific features or external tools that may be missing on some systems.
 */
public class Executor_exec_6_SUTest {

    @Test
    public void testExec() throws IOException {
        // Arrange: create a temporary working directory
        File workDir = Files.createTempDirectory("executor-test-").toFile();
        workDir.deleteOnExit();

        // Command to execute: java -version (writes version info to stderr, exits 0)
        String[] cmd = {"java", "-version"};

        // Dummy environment variable – we don't need to read it, just ensure it can be passed
        String[] env = {"FOO=BAR"};

        // Act: execute the command
        Executor exec = new Executor();
        int exitCode = exec.exec(cmd, env, workDir);

        // Assert: exit code should be 0
        assertEquals("Process should exit with code 0", 0, exitCode);

        // java -version writes to the error stream; capture it
        String err = exec.getError();
        assertNotNull("Error stream should not be null", err);
        // The output typically contains the word "java version" or "openjdk version"
        assertThat("Error output should contain a Java version string",
                err.toLowerCase(), anyOf(containsString("java version"), containsString("openjdk version")));

        // Stdout should be empty for this command
        String out = exec.getOut();
        assertTrue("Standard output should be empty for java -version", out == null || out.isEmpty());

        // Clean up the temporary directory (optional, as deleteOnExit is already set)
        // workDir.delete(); // not required for the test
    }
}
