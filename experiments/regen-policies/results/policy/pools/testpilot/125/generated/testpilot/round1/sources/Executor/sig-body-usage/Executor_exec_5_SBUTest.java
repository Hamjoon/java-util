package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test runs a harmless command that is guaranteed to be available on any
 * Java runtime – {@code java -version}.  The command writes its output to
 * {@code System.err}, so we verify that the error stream contains a version
 * string and that the standard output stream is empty.  The command is executed
 * in a temporary working directory to also cover the {@code dir} argument.
 */
public class Executor_exec_5_SBUTest {

    @Test
    public void testExec() throws Exception {
        // Arrange: create a temporary working directory
        Path tempDir = Files.createTempDirectory("executor-test-");
        File workDir = tempDir.toFile();

        // Act: execute the command
        Executor executor = new Executor();
        int exitCode = executor.exec("java -version", null, workDir);

        // Assert: exit code should be 0 (success)
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The Java version information is printed to the error stream
        String errorOutput = executor.getError();
        assertNotNull("Error output should not be null", errorOutput);
        // The exact wording differs between JDK vendors, but it always contains the word "version"
        assertThat("Error output should contain a version string", errorOutput,
                Matchers.containsString("version"));

        // Standard output should be empty for this command
        String standardOutput = executor.getOut();
        assertTrue("Standard output should be empty", standardOutput == null || standardOutput.trim().isEmpty());

        // Clean up the temporary directory
        Files.deleteIfExists(tempDir);
    }
}
