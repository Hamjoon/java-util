package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.anyOf;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 */
public class Executor_exec_4_SBDUTest {

    @Test
    public void testExec() {
        // Arrange: a command that is expected to be present on any JDK installation.
        // "java -version" prints the version information to STDERR and exits with 0.
        String[] cmd = {"java", "-version"};
        String[] env = null; // inherit current environment

        // Act
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, env);

        // Assert: the process should finish successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The version information is written to the error stream by the JDK.
        String errorOutput = executor.getError();
        assertNotNull("Error output should not be null", errorOutput);
        // Different JDK distributions use different prefixes (e.g., "java version" or "openjdk version").
        assertThat("Error output should contain the Java version string",
                errorOutput,
                anyOf(
                        Matchers.containsString("java version"),
                        Matchers.containsString("openjdk version")
                ));

        // Standard output should be empty for this command.
        String standardOutput = executor.getOut();
        assertNotNull("Standard output should not be null", standardOutput);
        assertTrue("Standard output should be empty for 'java -version'",
                standardOutput.trim().isEmpty());
    }
}
