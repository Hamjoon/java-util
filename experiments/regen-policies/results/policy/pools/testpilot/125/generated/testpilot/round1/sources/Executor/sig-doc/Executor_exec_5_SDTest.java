package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
public class Executor_exec_5_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. Normal command – should succeed and return 0.
        // Use a command that is available on all platforms with a Java runtime.
        // "java -version" prints version info and exits with status 0.
        int okResult = executor.exec("java -version", null, null);
        assertEquals("Expected successful execution to return 0", 0, okResult);

        // 2. Invalid command – should fail to start and return -1.
        int failResult = executor.exec("nonexistentcommand12345", null, null);
        assertEquals("Expected failure to return -1", -1, failResult);
    }
}
