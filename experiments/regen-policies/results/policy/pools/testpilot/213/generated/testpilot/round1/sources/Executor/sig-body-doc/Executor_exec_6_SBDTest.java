package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class Executor_exec_6_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. A valid command should return a non‑negative exit code (normally 0).
        String[] goodCmd = {"java", "-version"};
        int goodResult = executor.exec(goodCmd, null, null);
        assertTrue("Expected a non‑negative exit code for a valid command, got " + goodResult,
                goodResult >= 0);

        // 2. An invalid command should trigger the catch block and return -1.
        String[] badCmd = {"nonexistentcommand12345"};
        int badResult = executor.exec(badCmd, null, null);
        assertEquals("Expected -1 for a command that cannot be started", -1, badResult);
    }
}
