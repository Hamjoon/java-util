package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SBTest {

    @Test
    public void testExec() {
        // Arrange: an obviously invalid command that will cause Runtime.exec to throw an IOException
        String[] cmd = new String[] { "this_command_does_not_exist_12345" };
        String[] env = null; // use the current environment

        Executor executor = new Executor();

        // Act: invoke the method under test
        int exitCode = executor.exec(cmd, env);

        // Assert: the method should catch the exception and return -1
        assertEquals("Executor should return -1 when the command cannot be executed", -1, exitCode);
    }
}
