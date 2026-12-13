package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- Successful execution -------------------------------------------------
        // Use a command that is expected to exist on any Java runtime environment.
        // "java -version" prints the version and exits with status 0.
        int successExit = executor.exec("java -version", null);
        assertEquals("Expected successful execution to return exit code 0", 0, successExit);

        // ---- Failure execution ----------------------------------------------------
        // Use a deliberately bogus command name; Runtime.exec should throw an IOException,
        // which the Executor implementation catches and translates to -1.
        int failureExit = executor.exec("nonexistentcommand12345", null);
        assertEquals("Expected failure to return -1", -1, failureExit);
    }
}
