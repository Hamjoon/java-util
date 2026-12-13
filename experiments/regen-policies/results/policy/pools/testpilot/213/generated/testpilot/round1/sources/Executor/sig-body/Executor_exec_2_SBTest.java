package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBTest {

    @Test
    public void testExec() {
        // Provide a command that is guaranteed not to exist.
        // Runtime.exec will throw an IOException, which Executor.exec catches
        // and returns -1.
        String[] invalidCommand = {"nonexistentcommand_which_is_unlikely_to_exist_12345"};
        Executor executor = new Executor();
        int result = executor.exec(invalidCommand);
        assertEquals("Executor should return -1 when the command cannot be executed", -1, result);
    }
}
