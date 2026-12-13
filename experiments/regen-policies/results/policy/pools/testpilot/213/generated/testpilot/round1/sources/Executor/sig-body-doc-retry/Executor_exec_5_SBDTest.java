package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
public class Executor_exec_5_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- Successful execution -------------------------------------------------
        // Choose a command that is guaranteed to exit with a non‑error status on the current OS.
        String successCommand;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd to exit with code 0 (the /b flag is required to set the exit code)
            successCommand = "cmd /c \"exit /b 0\"";
        } else {
            // Unix/Linux/macOS: use the built‑in true command which always exits with 0
            successCommand = "true";
        }

        int successResult = executor.exec(successCommand, null, null);
        // The method should return a non‑negative exit value for a command that runs successfully.
        assertTrue("Executor should return a non‑negative exit code for a successful command",
                successResult >= 0);
        // It must not be the error sentinel value used by Executor for failures.
        assertNotEquals("Executor should not return -1 for a successful command", -1, successResult);

        // ---- Failure execution ----------------------------------------------------
        // Use a command that does not exist; Runtime.exec will throw an IOException,
        // which the Executor implementation catches and translates to -1.
        String failureCommand = "nonexistentcommandXYZ12345";

        int failureResult = executor.exec(failureCommand, null, null);
        // The method should return -1 when the command cannot be started
        assertEquals("Executor should return -1 when the command cannot be executed", -1, failureResult);
    }
}
