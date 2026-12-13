package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // ---- Successful execution ----
        // The 'true' command exists on Unix‑like systems and exits with status 0.
        // It produces no output, which makes it ideal for a deterministic test.
        int successCode = exec.exec(new String[]{"true"});
        assertEquals("The 'true' command should return exit code 0", 0, successCode);
        // The Executor should capture empty stdout and stderr.
        assertTrue("Standard output should be empty", exec.getOut() == null || exec.getOut().trim().isEmpty());
        assertTrue("Standard error should be empty", exec.getError() == null || exec.getError().trim().isEmpty());

        // ---- Failure execution (command not found) ----
        // An invalid command should cause Runtime.exec to throw an exception,
        // which the Executor implementation translates to a return value of -1.
        int failureCode = exec.exec(new String[]{"nonexistent_command_12345"});
        assertEquals("A non‑existent command should return -1", -1, failureCode);
        // When a command cannot be started, the captured streams are expected to be empty.
        assertTrue("Standard output should be empty on failure", exec.getOut() == null || exec.getOut().trim().isEmpty());
        assertTrue("Standard error should be empty on failure", exec.getError() == null || exec.getError().trim().isEmpty());
    }
}
