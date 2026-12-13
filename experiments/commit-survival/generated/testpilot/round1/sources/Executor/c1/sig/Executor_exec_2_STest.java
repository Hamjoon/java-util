package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_STest {

    @Test
    public void testExec() {
        // Arrange: a simple command that should succeed on *nix systems.
        // Using 'sh -c "echo hello"' ensures the command exists and exits with status 0.
        String[] cmd = new String[] { "sh", "-c", "echo hello" };
        Executor executor = new Executor();

        // Act: execute the command.
        int exitCode;
        try {
            exitCode = executor.exec(cmd);
        } catch (Exception e) {
            // If any exception is thrown the test should fail.
            fail("Execution threw an unexpected exception: " + e);
            return; // unreachable, but keeps the compiler happy.
        }

        // Assert: the command should complete successfully with exit code 0.
        assertEquals("The command should exit with status 0", 0, exitCode);
    }
}
