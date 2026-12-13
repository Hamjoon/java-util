package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // 1. A command that should exist on any JVM host – the java launcher itself.
        //    java -version prints the version and exits with status 0.
        int exitCodeValid = exec.exec("java -version", null);
        // The exact value may be 0 or a positive value depending on the JDK,
        // but it must not be the error sentinel (-1).
        assertTrue("Expected a non‑error exit code for a valid command", exitCodeValid != -1);

        // 2. A command that is guaranteed not to exist – we expect the method to
        //    catch the exception and return -1.
        int exitCodeInvalid = exec.exec("nonexistentcommand12345", null);
        assertEquals("Expected -1 when the command cannot be started", -1, exitCodeInvalid);
    }
}
