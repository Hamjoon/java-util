package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // A simple command that should succeed on any POSIX‑compatible system.
        // The command "echo" exists on Windows, macOS and Linux and returns exit code 0.
        int success = executor.exec("echo test");
        assertEquals("exec should return 0 for a successful command", 0, success);

        // An obviously invalid command – the OS will throw an IOException,
        // which the exec method catches and translates to -1.
        int failure = executor.exec("nonexistentcommand12345");
        assertEquals("exec should return -1 when the command cannot be started", -1, failure);
    }
}
