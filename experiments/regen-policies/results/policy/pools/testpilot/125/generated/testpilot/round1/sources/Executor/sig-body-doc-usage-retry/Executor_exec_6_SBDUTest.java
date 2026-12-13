package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.containsString;

import java.io.File;
import java.nio.file.Files;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 */
public class Executor_exec_6_SBDUTest {

    @Test
    public void testExec() throws Exception {
        // Arrange: create a temporary working directory and a simple command.
        File workDir = Files.createTempDirectory("execTestDir").toFile();
        // The command "java -version" is available on any JDK and returns exit code 0.
        String[] cmd = {"java", "-version"};

        // Act: execute the command with no extra environment variables.
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, null, workDir);

        // Assert: the process started successfully (exit code not -1) and returned 0.
        assertNotEquals("Process failed to start (returned -1)", -1, exitCode);
        assertEquals("Unexpected exit code from java -version", 0, exitCode);

        // The version information is printed to the error stream by the JDK,
        // so we verify that the captured error output contains the expected text.
        String errorOutput = executor.getError();
        assertNotNull("Error output should not be null", errorOutput);
        // Different JDK distributions may output either "java version" or "openjdk version".
        assertThat("Error output should contain Java version information",
                errorOutput,
                anyOf(containsString("java version"), containsString("openjdk version")));
    }
}
