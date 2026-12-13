package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBDTest {

    @Test
    public void testExecReturnsMinusOneWhenCommandArrayIsNull() {
        Executor executor = new Executor();
        // Cast null to String[] to disambiguate the overloaded exec methods
        int result = executor.exec((String[]) null);
        assertEquals("Executor.exec should return -1 when a null command array is supplied", -1, result);
    }
}
