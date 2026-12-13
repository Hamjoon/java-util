package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
public class Executor_exec_5_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. Verify that a valid command returns a non‑negative exit code (normally 0).
        String os = System.getProperty("os.name").toLowerCase();
        String validCommand;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            validCommand = "cmd /c exit 0";
        } else {
            // Unix‑like: use sh to exit with code 0
            validCommand = "sh -c \"exit 0\"";
        }

        int exitCode = executor.exec(validCommand, null, null);
        // The contract says 0 typically indicates success; any non‑negative value is acceptable.
        assertTrue("Expected a non‑negative exit code for a valid command, got " + exitCode,
                exitCode >= 0);

        // 2. Verify that an invalid command results in the documented error value (-1).
        int errorCode = executor.exec("nonexistentcommand12345", null, null);
        assertEquals("Expected -1 for a command that cannot be started", -1, errorCode);
    }
}
