package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. A command that should succeed (exit code 0)
        String[] successCmd = {"sh", "-c", "exit 0"};
        int successResult = executor.exec(successCmd);
        assertEquals("Executor should return 0 for a successful command", 0, successResult);

        // 2. A command that deliberately exits with a non‑zero status
        String[] failCmd = {"sh", "-c", "exit 3"};
        int failResult = executor.exec(failCmd);
        assertEquals("Executor should return the actual exit code of the process", 3, failResult);

        // 3. A command that cannot be started – should result in -1 per the Javadoc
        String[] badCmd = {"nonexistentcommand"};
        int badResult = executor.exec(badCmd);
        assertEquals("Executor should return -1 when the process cannot be started", -1, badResult);
    }
}
