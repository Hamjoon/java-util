package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getOut()}.
 */
public class Executor_getOut_8_SBUTest {

    @Test
    public void testGetOut() {
        Executor exec = new Executor();

        // Choose a command that works on both Windows and Unix-like systems.
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String firstCmd = isWindows ? "cmd /c echo HelloWorld" : "echo HelloWorld";

        // Execute the first command and verify the output.
        int exitCode1 = exec.exec(firstCmd);
        assertEquals("First command should exit with code 0", 0, exitCode1);

        String out1 = exec.getOut();
        assertNotNull("Output should not be null after first exec", out1);
        assertThat("First command output should be 'HelloWorld'",
                out1.trim(), Matchers.equalTo("HelloWorld"));

        // Execute a second command to ensure getOut reflects the latest execution.
        String secondCmd = isWindows ? "cmd /c echo Bye" : "echo Bye";
        int exitCode2 = exec.exec(secondCmd);
        assertEquals("Second command should exit with code 0", 0, exitCode2);

        String out2 = exec.getOut();
        assertNotNull("Output should not be null after second exec", out2);
        assertThat("Second command output should be 'Bye'",
                out2.trim(), Matchers.equalTo("Bye"));
    }
}
