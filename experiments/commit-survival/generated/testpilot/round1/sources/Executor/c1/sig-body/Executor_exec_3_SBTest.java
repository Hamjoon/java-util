package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Use a command that is guaranteed to fail on any platform.
        // The exec method should catch the exception and return -1.
        int result = executor.exec("this_command_does_not_exist_12345", null);

        assertEquals("Executor.exec should return -1 when the command cannot be executed", -1, result);
    }
}
