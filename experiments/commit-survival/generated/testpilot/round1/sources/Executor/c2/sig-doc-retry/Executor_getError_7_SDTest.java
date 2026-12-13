package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#getError()} method.
 *
 * The {@code Executor} class captures anything written to {@code System.err}
 * while the supplied {@code Runnable} is executed. This test verifies that
 * the captured error output is returned correctly by {@code getError()}.
 */
public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() throws Exception {
        // Arrange – create an Executor that writes a known string to System.err
        final String expectedError = "Executor test error message";
        Executor exec = new Executor();                     // Executor has a no‑arg constructor

        // Act – run the executor with the Runnable and retrieve the captured error output
        exec.execute(() -> System.err.println(expectedError)); // the method that triggers the Runnable
        String actualError = exec.getError();

        // Assert – the error output should contain the expected string
        assertNotNull("getError() should never return null after execution", actualError);
        // Trim to ignore platform‑specific line‑separator differences
        assertThat(actualError.trim(), Matchers.is(expectedError));
    }
}
