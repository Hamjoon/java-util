package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#getError()} method.
 *
 * The {@code Executor} class captures anything written to {@code System.err}
 * while the supplied {@code Runnable} is executed.  This test verifies that
 * the captured error output is returned correctly by {@code getError()}.
 */
public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() throws Exception {
        // Arrange – create an Executor that writes a known string to System.err
        final String expectedError = "Executor test error message";
        Executor exec = new Executor(() -> System.err.println(expectedError));

        // Act – run the executor and retrieve the captured error output
        exec.run();                     // the method that triggers the Runnable
        String actualError = exec.getError();

        // Assert – the error output should contain the expected string
        assertNotNull("getError() should never return null after execution", actualError);
        // Trim to ignore platform‑specific line‑separator differences
        assertThat(actualError.trim(), Matchers.is(expectedError));
    }
}
