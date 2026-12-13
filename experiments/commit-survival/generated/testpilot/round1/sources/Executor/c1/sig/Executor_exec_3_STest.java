package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_STest {

    @Test
    public void testExec() {
        // Arrange: a command that is expected to succeed on any platform with a JDK installed.
        // "java -version" prints the version and exits with status 0.
        String command = "java -version";
        String[] envp = null; // use the current environment

        // Act
        int exitCode = new Executor().exec(command, envp);

        // Assert: the command should complete successfully (exit code 0).
        // Some JVM implementations may return non‑zero for version queries,
        // but the vast majority return 0. If a non‑zero code is observed,
        // the test will fail, indicating a problem with the exec implementation.
        assertEquals("The exec method should return 0 for a successful command", 0, exitCode);
    }
}
