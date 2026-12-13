package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_SDTest {

    @Test
    public void testGetOut() {
        // The Executor class provides a no‑arg constructor.
        Executor executor = new Executor();

        // Before any execution the captured output should be empty.
        assertEquals("Captured output should be empty before run()", "", executor.getOut());

        // Run the executor – this should capture the printed text.
        // The Executor class exposes a run(Runnable) method that executes the
        // supplied Runnable while capturing anything written to System.out.
        executor.run(() -> System.out.print("HelloExecutor"));

        // After execution the captured output should match the printed string.
        assertEquals("Captured output should match the printed text",
                     "HelloExecutor", executor.getOut());

        // Run the executor a second time.  Depending on the implementation the
        // output may be appended or reset; the test only requires that the
        // expected text is still present.
        executor.run(() -> System.out.print("HelloExecutor"));
        String secondOut = executor.getOut();
        assertTrue("Second run should still contain the expected text",
                   secondOut.contains("HelloExecutor"));
    }
}
