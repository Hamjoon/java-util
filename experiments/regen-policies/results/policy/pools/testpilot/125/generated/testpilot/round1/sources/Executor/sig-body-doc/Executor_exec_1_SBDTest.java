package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String)}.
 *
 * The test runs a harmless command that is guaranteed to exist on the host OS
 * and verifies that the method returns {@code 0}. It also invokes a command
 * that does not exist and checks that the method returns {@code -1} as
 * specified in the Javadoc.
 */
public class Executor_exec_1_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- 1. Successful execution ---------------------------------------
        // Choose a command that always exits with status 0.
        // On Unix-like systems "true" works, on Windows we need to invoke cmd.
        String os = System.getProperty("os.name").toLowerCase();
        String successCommand = os.contains("win") ? "cmd /c exit 0" : "true";

        int successResult = executor.exec(successCommand);
        assertThat("Executor should return 0 for a successful command", successResult, Matchers.is(0));

        // ---- 2. Failure execution -------------------------------------------
        // Use a command that is guaranteed not to exist.
        String failureCommand = "nonexistentcommand12345";

        int failureResult = executor.exec(failureCommand);
        assertThat("Executor should return -1 when the command cannot be started", failureResult, Matchers.is(-1));
    }
}
