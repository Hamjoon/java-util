package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_exec_3_SDUTest {

    @Test
    public void testExec() {
        // Arrange: create the executor and a custom environment variable
        Executor executor = new Executor();
        String[] env = {"TEST_VAR=JUnitTest"};

        // Act: execute the 'env' command (lists environment) with the custom env
        int exitCode = executor.exec("env", env);
        String out = executor.getOut();
        String err = executor.getError();

        // Assert: the command should succeed, the output must contain our variable,
        // and there should be no error output.
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertThat("Output should contain the environment variable", out,
                Matchers.containsString("TEST_VAR=JUnitTest"));
        assertTrue("Error output should be empty", err == null || err.isEmpty());
    }
}
