package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SBTest {

    @Test
    public void testExec() {
        // Use a command that is guaranteed not to exist.
        // The Executor.exec method catches any Exception and returns -1.
        String bogusCommand = "this_command_should_not_exist_12345";

        // Executor.exec is an instance method, so we need an object.
        Executor executor = new Executor();
        int result = executor.exec(bogusCommand);

        assertEquals("Executor.exec should return -1 when the command cannot be executed", -1, result);
    }
}
