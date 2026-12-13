package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Passing a null command should cause Runtime.exec to throw a NullPointerException,
        // which Executor.exec catches and translates into a return value of -1.
        // Cast the nulls to the appropriate types to avoid overload ambiguity.
        int result = executor.exec((String) null, (String[]) null);
        assertEquals("Executor.exec should return -1 when the command is null", -1, result);
    }
}
