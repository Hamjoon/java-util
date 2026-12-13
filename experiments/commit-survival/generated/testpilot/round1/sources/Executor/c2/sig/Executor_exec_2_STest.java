package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_STest {

    @Test
    public void testExec() {
        // Arrange: create an Executor instance and a command that is expected to succeed.
        Executor executor = new Executor();
        // The 'java -version' command prints the Java version and exits with status 0 on all
        // platforms where the JDK/JRE is correctly installed (which is true for the test runner).
        String[] cmd = {"java", "-version"};

        // Act: execute the command.
        int exitCode = executor.exec(cmd);

        // Assert: a successful execution should return 0.
        assertEquals("Executor should return 0 for a successful command", 0, exitCode);
    }
}
