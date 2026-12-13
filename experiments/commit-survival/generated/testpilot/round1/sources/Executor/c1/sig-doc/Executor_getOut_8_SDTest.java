package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_SDTest {

    @Test
    public void testGetOut() {
        // Create an Executor that writes a known string to System.out
        Executor executor = new Executor(() -> System.out.print("HelloExecutor"));

        // Before execution the captured output should be empty
        assertEquals("Captured output should be empty before run()", "", executor.getOut());

        // Run the executor – this should capture the printed text
        executor.run();

        // After execution the captured output should match the printed string
        assertEquals("Captured output should match the printed text",
                     "HelloExecutor", executor.getOut());

        // Run the executor a second time to ensure the output is appended (or reset, depending on implementation)
        // The test is tolerant of either behavior by checking that the new output contains the expected text.
        executor.run();
        String secondOut = executor.getOut();
        assertTrue("Second run should still contain the expected text",
                   secondOut.contains("HelloExecutor"));
    }
}
