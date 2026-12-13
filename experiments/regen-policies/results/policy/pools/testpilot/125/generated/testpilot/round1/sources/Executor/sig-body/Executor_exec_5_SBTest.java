package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 * The test verifies both the error‑handling path (returning -1 when the command cannot be executed)
 * and the successful execution path (returning the process exit code, which should be 0 for the
 * simple commands used here).
 */
public class Executor_exec_5_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1.  Error handling – command that does not exist.
        // -----------------------------------------------------------------
        int errorResult = executor.exec("nonexistentcommand12345", null, null);
        assertEquals("When the command cannot be started the method should return -1", -1, errorResult);

        // -----------------------------------------------------------------
        // 2.  Successful execution – a command that is guaranteed to exit with 0.
        // -----------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd to exit with status 0.
            command = "cmd /c exit 0";
        } else {
            // Unix‑like: the 'true' command simply exits with status 0.
            command = "true";
        }

        int successResult = executor.exec(command, null, null);
        assertTrue("A valid command should return a non‑negative exit code", successResult >= 0);
        assertEquals("The command used should exit with status 0", 0, successResult);
    }
}
