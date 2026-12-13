package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_STest {

    @Test
    public void testGetOut() {
        // Arrange: create an Executor instance
        Executor executor = new Executor();

        // Act: execute a simple command that writes to standard output.
        // The command "echo hello" works on Unix‑like systems (the typical CI environment for these tests).
        // If the command fails, the test will surface the problem.
        try {
            executor.exec("echo hello");
        } catch (Exception e) {
            fail("Execution of the test command threw an exception: " + e);
        }

        // Assert: getOut() should return a non‑null string containing the expected output.
        String out = executor.getOut();
        assertNotNull("getOut() returned null", out);
        // Trim to avoid platform‑specific line‑ending differences.
        assertTrue("Output should contain the word 'hello'", out.trim().contains("hello"));
    }
}
