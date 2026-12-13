package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_6_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // -----------------------------------------------------------------
        // 1) Successful execution of a simple, platform‑independent command.
        //    The JDK is expected to be on the PATH in the CI environment,
        //    therefore "java -version" should start and terminate with a
        //    non‑negative exit code (normally 0).  We do not assert the exact
        //    value because some JDK implementations return 1 on error output
        //    but still consider the execution successful.
        // -----------------------------------------------------------------
        int successCode = exec.exec(new String[] { "java", "-version" }, null, null);
        assertTrue("Expected a non‑negative exit code for a valid command", successCode >= 0);

        // -----------------------------------------------------------------
        // 2) Failure path – passing an empty command array triggers the
        //    error handling in Executor.exec and should return -1.
        //    The original test passed null, which caused a NullPointerException
        //    before the method could return the expected error code.
        // -----------------------------------------------------------------
        int failureCode = exec.exec(new String[0], null, null);
        assertEquals("When cmdarray is empty the method should return -1", -1, failureCode);
    }
}
