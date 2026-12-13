package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 */
public class Executor_exec_4_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1.  Verify that an invalid command results in the error code -1.
        // -----------------------------------------------------------------
        String[] invalidCmd = new String[]{"nonexistentcommand12345"};
        int invalidResult = executor.exec(invalidCmd, null);
        assertEquals("Exec should return -1 for a command that cannot be started", -1, invalidResult);

        // -----------------------------------------------------------------
        // 2.  Verify that a valid, no‑op command returns a non‑negative exit code.
        // -----------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String[] validCmd;
        if (os.contains("win")) {
            // Windows: use cmd /c exit 0
            validCmd = new String[]{"cmd", "/c", "exit", "0"};
        } else {
            // Unix‑like: use sh -c 'exit 0'
            validCmd = new String[]{"sh", "-c", "exit 0"};
        }

        int validResult = executor.exec(validCmd, null);
        // The exact exit code depends on Executor.runIt implementation,
        // but it should be >= 0 for a successfully started process.
        assertThat("Exec should return a non‑negative exit code for a successful command",
                validResult, Matchers.greaterThanOrEqualTo(0));
    }
}
