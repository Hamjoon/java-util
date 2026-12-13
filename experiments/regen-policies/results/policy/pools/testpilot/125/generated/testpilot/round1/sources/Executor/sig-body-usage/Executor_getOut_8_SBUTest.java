package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_getOut_8_SBUTest {

    @Test
    public void testGetOut() {
        Executor exec = new Executor();

        // First command – should produce "hello"
        int exitCode1 = exec.exec("echo hello");
        assertEquals("First command should succeed", 0, exitCode1);
        String out1 = exec.getOut();
        assertNotNull("Output should not be null after exec", out1);
        // Trim to ignore platform‑specific line endings
        assertEquals("Output should be 'hello'", "hello", out1.trim());

        // Second command – should replace previous output with "world"
        int exitCode2 = exec.exec("echo world");
        assertEquals("Second command should succeed", 0, exitCode2);
        String out2 = exec.getOut();
        assertNotNull("Output should not be null after second exec", out2);
        assertEquals("Output should be 'world'", "world", out2.trim());

        // Verify that the new output is different from the old one
        assertThat("New output should differ from previous", out2, Matchers.not(Matchers.equalTo(out1)));
    }
}
