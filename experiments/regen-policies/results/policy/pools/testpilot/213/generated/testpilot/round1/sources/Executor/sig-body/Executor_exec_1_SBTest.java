package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // A simple, cross‑platform command that should succeed.
        // On Unix-like systems "echo" exists; on Windows it is also available.
        int successResult = executor.exec("echo test");
        // The exec method returns the process exit code on success (normally 0).
        // We only assert that it is non‑negative to accommodate any platform‑specific
        // exit code that still indicates success.
        assertTrue("Expected a non‑negative exit code for a valid command", successResult >= 0);

        // An obviously invalid command should trigger the exception handling path
        // and cause exec to return -1.
        int failureResult = executor.exec("nonexistentcommand_12345");
        assertEquals("Expected -1 for an invalid command", -1, failureResult);
    }
}
