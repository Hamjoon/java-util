package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SDTest {

    @Test
    public void testExec() {
        // Arrange: create an Executor instance.
        Executor executor = new Executor();

        // Act: try to execute a command that is guaranteed not to exist.
        // The implementation of Executor.exec(String) is expected to catch the
        // IOException thrown by Runtime.exec and return -1 in that case.
        int exitCode = executor.exec("nonexistentcommand12345");

        // Assert: the method should return -1 to indicate the error condition.
        assertEquals("Executor.exec should return -1 when the command cannot be started",
                     -1, exitCode);
    }
}
