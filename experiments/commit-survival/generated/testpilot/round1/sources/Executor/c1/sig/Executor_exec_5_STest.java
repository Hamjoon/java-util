package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 * The test runs a simple, platform‑independent command (the Java executable itself)
 * and verifies that a successful execution returns exit code 0, while an
 * intentionally malformed command returns a non‑zero exit code.
 */
public class Executor_exec_5_STest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. A command that should succeed on any platform where Java is installed.
        //    "java -version" prints version info and exits with 0.
        int successCode = executor.exec("java -version", null, null);
        assertEquals("Expected exit code 0 for a successful command", 0, successCode);

        // 2. A command that is guaranteed to fail (invalid option to java).
        //    The exit code should be non‑zero.
        int failureCode = executor.exec("java -invalidOptionThatDoesNotExist", null, null);
        assertTrue("Expected non‑zero exit code for a failing command", failureCode != 0);
    }
}
