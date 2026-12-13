package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getOut()}.
 */
public class Executor_getOut_8_SDUTest {

    @Test
    public void testGetOut() {
        Executor exec = new Executor();

        // Before any command is executed getOut() should return null
        assertNull("getOut() should be null before any exec()", exec.getOut());

        // Choose a simple command that works on both Unix-like and Windows platforms
        String os = System.getProperty("os.name").toLowerCase();
        String firstCmd = os.contains("win") ? "cmd /c echo HelloWorld" : "echo HelloWorld";
        String secondCmd = os.contains("win") ? "cmd /c echo SecondLine" : "echo SecondLine";

        // Execute first command and verify output
        int exitCode1 = exec.exec(firstCmd);
        assertEquals("First command should exit with code 0", 0, exitCode1);
        String out1 = exec.getOut();
        assertNotNull("Output after first exec should not be null", out1);
        assertThat("Output of first command should be 'HelloWorld'",
                out1.trim(), Matchers.equalTo("HelloWorld"));

        // Execute second command and verify that getOut() reflects the new output
        int exitCode2 = exec.exec(secondCmd);
        assertEquals("Second command should exit with code 0", 0, exitCode2);
        String out2 = exec.getOut();
        assertNotNull("Output after second exec should not be null", out2);
        assertThat("Output of second command should be 'SecondLine'",
                out2.trim(), Matchers.equalTo("SecondLine"));
    }
}
