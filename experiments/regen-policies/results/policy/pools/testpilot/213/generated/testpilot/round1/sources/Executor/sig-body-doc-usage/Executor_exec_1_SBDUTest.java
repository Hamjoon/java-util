package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code exec(String)} method of {@link Executor}.
 */
public class Executor_exec_1_SBDUTest {

    @Test
    public void testExec() {
        // Arrange: create the executor instance.
        Executor exec = new Executor();

        // Act: run a command that is guaranteed to exist on any JVM host.
        // "java -version" prints version information to stderr and exits with code 0.
        int exitCode = exec.exec("java -version");

        // Assert: the process should finish successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The version information is written to the error stream by the JDK,
        // so we verify that the captured error output contains the expected text.
        String errorOutput = exec.getError();
        assertNotNull("Error output should not be null", errorOutput);
        assertThat("Error output should contain the Java version string",
                errorOutput, Matchers.containsString("java version"));

        // Standard output should be empty (or at least not null) for this command.
        String standardOutput = exec.getOut();
        assertNotNull("Standard output should not be null", standardOutput);
    }
}
