package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class Executor_exec_3_SBUTest {

    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUpStreams() {
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void restoreStreams() {
        System.setErr(originalErr);
    }

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // Use a command that is guaranteed to fail on any platform.
        // The failure should be caught by Executor and result in a return value of -1.
        int exitCode = exec.exec("nonexistentcommand_which_is_sure_to_fail_12345", null);

        // Verify that the method returns the error sentinel value.
        assertEquals("Executor should return -1 when the command cannot be started", -1, exitCode);

        // Verify that an error message was printed to System.err.
        String errOutput = errContent.toString();
        assertTrue("System.err should contain a helpful message",
                errOutput.contains("Error occurred executing command"));
        assertTrue("System.err should contain the command that failed",
                errOutput.contains("nonexistentcommand_which_is_sure_to_fail_12345"));
    }
}
