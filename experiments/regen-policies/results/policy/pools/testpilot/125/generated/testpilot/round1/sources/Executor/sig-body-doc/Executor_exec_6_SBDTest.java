package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1) Successful execution – the Java executable should be on the
        //    test machine's PATH and return a zero (or positive) exit code.
        // -----------------------------------------------------------------
        String[] successCmd = {"java", "-version"};
        int successResult = executor.exec(successCmd, null, null);
        // The method returns the exit value of the process; a non‑negative
        // value indicates the process started and completed.
        assertTrue("Expected a non‑negative exit code for a valid command",
                successResult >= 0);

        // -----------------------------------------------------------------
        // 2) Failure execution – an invalid command should cause an exception
        //    inside exec and the method must return -1.
        // -----------------------------------------------------------------
        String[] failureCmd = {"nonexistentcommand"};
        int failureResult = executor.exec(failureCmd, null, null);
        assertEquals("Expected -1 when the command cannot be started", -1, failureResult);
    }
}
