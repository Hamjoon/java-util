package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#exec(String, String[])} method.
 *
 * The test chooses a command that is guaranteed to exit with status code 0 on the
 * underlying operating system:
 * <ul>
 *   <li>On Windows: {@code cmd /c exit 0}</li>
 *   <li>On Unix/Linux/macOS: {@code true}</li>
 * </ul>
 *
 * The test also verifies that passing {@code null} for the environment array does
 * not cause a {@link NullPointerException} and that the returned exit code is 0.
 */
public class Executor_exec_3_STest {

    @Test
    public void testExec() throws Exception {
        // Determine a platform‑specific command that exits with status 0.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0.
            command = "cmd /c exit 0";
        } else {
            // Unix‑like: the 'true' command always exits with 0.
            command = "true";
        }

        // Execute the command with a null environment (should be treated as the
        // current process environment).
        int exitCode = Executor.exec(command, null);

        // Verify that the command succeeded (exit code 0).  Some JVMs may return
        // a non‑zero value for certain edge cases; we assert that the value is
        // non‑negative and, for the known commands, exactly zero.
        assertThat("Exit code should be non‑negative", exitCode, Matchers.greaterThanOrEqualTo(0));
        assertEquals("The command should exit with status 0", 0, exitCode);
    }
}
