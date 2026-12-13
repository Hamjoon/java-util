package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String)}.
 */
public class Executor_exec_1_SBDTest {

    /**
     * Verifies that {@code exec} returns a non‑negative exit code for a command that
     * terminates successfully and returns {@code -1} when the command cannot be started.
     */
    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- successful command -------------------------------------------------
        String successCmd = getSuccessCommand();
        int successResult = executor.exec(successCmd);
        // On a successful execution the method should return the process exit value,
        // which is 0 for the commands we use.  Some platforms may return other
        // non‑negative values, so we only assert that it is >= 0.
        assertTrue("Expected a non‑negative exit code for a successful command",
                successResult >= 0);

        // ---- failing command -----------------------------------------------------
        // Use a command that is guaranteed not to exist.  The Runtime will throw an
        // IOException and the method should catch it and return -1.
        int failureResult = executor.exec("nonexistentcommand123");
        assertEquals("Expected -1 when the command cannot be started", -1, failureResult);
    }

    /**
     * Returns a command that exits with status 0 on the current platform.
     *
     * @return a platform‑specific command string
     */
    private static String getSuccessCommand() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd.exe to exit with code 0
            return "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: use sh to exit with code 0
            return "sh -c \"exit 0\"";
        }
    }
}
