package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_STest {

    @Test
    public void testExec() {
        // Arrange: a simple command that is guaranteed to exist on any JDK installation.
        // "java -version" prints the version to stderr and exits with status 0.
        String[] cmd = new String[] { "java", "-version" };
        String[] env = null; // inherit the current environment

        // Act
        int exitCode;
        try {
            Executor executor = new Executor();
            exitCode = executor.exec(cmd, env);
        } catch (Exception e) {
            // If any exception is thrown the test should fail.
            fail("Executor.exec threw an exception: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Assert: the command should complete successfully with exit code 0.
        assertEquals("Expected exit code 0 for 'java -version' command", 0, exitCode);
    }
}
