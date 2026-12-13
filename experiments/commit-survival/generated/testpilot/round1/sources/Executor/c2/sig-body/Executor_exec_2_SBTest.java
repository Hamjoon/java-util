package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Use a command that is guaranteed not to exist. The exec method should catch the
        // exception thrown by Runtime.exec and return -1 as per its implementation.
        String[] invalidCommand = new String[] { "this_command_does_not_exist_12345" };

        int result = executor.exec(invalidCommand);

        // The method should return -1 when the command cannot be started.
        assertEquals("Executor.exec should return -1 for an invalid command", -1, result);
    }
}
