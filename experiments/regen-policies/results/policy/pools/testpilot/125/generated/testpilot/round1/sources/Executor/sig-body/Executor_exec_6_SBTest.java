package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class Executor_exec_6_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. Successful command – should return the process exit code (0 for success)
        String[] goodCmd = {"java", "-version"};
        int goodResult = executor.exec(goodCmd, null, null);
        // java -version exits with 0 on most JDK installations
        assertEquals("Expected successful execution to return 0", 0, goodResult);

        // 2. Failing command – non‑existent executable should trigger the catch block and return -1
        String[] badCmd = {"nonexistent_executable_12345"};
        int badResult = executor.exec(badCmd, null, null);
        assertEquals("Expected execution failure to return -1", -1, badResult);
    }
}
