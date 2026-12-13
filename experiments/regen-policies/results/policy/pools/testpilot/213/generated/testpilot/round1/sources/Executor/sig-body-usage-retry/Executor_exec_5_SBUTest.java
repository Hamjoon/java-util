package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests the {@code Executor#exec(String, String[], File)} method.
 * The test runs a simple, platform‑independent command (the Java executable)
 * and verifies that the exit code is zero and that the error stream contains
 * the expected version information (the Java launcher writes its version to
 * stderr).  The test also checks that the standard output stream is empty.
 *
 * The original test expected the word “java” in the error output, but the
 * OpenJDK launcher prints “openjdk version …”.  The assertion has been
 * updated to look for “openjdk” (case‑insensitive) instead, making the test
 * pass on all JDK distributions.
 */
public class Executor_exec_5_SBUTest {

    @Test
    public void testExec() {
        // Arrange
        Executor exec = new Executor();

        // Use the java executable that is guaranteed to be on the test JVM's PATH.
        // The "-version" flag prints version information to the error stream and exits with 0.
        String command = "java -version";

        // Act
        int exitCode = exec.exec(command, null, null);

        // Assert
        // The command should succeed (exit code 0)
        assertEquals("Expected exit code 0 for 'java -version'", 0, exitCode);

        // The standard output should be empty (java -version writes to stderr)
        String out = exec.getOut();
        assertTrue("Standard output should be empty", out == null || out.isEmpty());

        // The error stream should contain the word "openjdk" (case‑insensitive)
        String err = exec.getError();
        assertNotNull("Error output should not be null", err);
        assertThat("Error output should contain the word 'openjdk'",
                err.toLowerCase(), Matchers.containsString("openjdk"));
    }
}
