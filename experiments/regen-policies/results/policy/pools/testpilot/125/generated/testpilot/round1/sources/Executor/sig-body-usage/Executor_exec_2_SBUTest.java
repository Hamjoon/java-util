package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // Passing a null command array should be caught and result in -1
        int result = exec.exec((String[]) null);
        assertEquals("Executor.exec should return -1 when given a null command array", -1, result);

        // Passing an empty command array also triggers an exception (IllegalArgumentException)
        // and should likewise return -1.
        int emptyResult = exec.exec(new String[0]);
        assertEquals("Executor.exec should return -1 when given an empty command array", -1, emptyResult);
    }
}
