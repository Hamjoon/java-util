package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Use a command that is guaranteed to fail on any platform.
        // "nonexistentcommand12345" is unlikely to exist.
        String[] cmd = new String[] { "nonexistentcommand12345" };

        int result = executor.exec(cmd);

        // The exec method catches any exception and returns -1.
        assertEquals("Executor should return -1 when the command cannot be executed", -1, result);
    }
}
