package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class Executor_exec_6_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. Successful execution – java -version should exist on any JDK/JRE used for the test.
        String[] successCmd = new String[] { "java", "-version" };
        int successResult = executor.exec(successCmd, null, null);
        // The command should complete normally and return the process exit value (0 for success).
        assertEquals("Expected successful execution to return 0", 0, successResult);

        // 2. Failing execution – a clearly invalid command should cause Runtime.exec to throw
        // an IOException, which Executor.exec catches and translates to -1.
        String[] failCmd = new String[] { "nonexistentcommand12345" };
        int failResult = executor.exec(failCmd, null, null);
        assertEquals("Expected failure execution to return -1", -1, failResult);
    }
}
