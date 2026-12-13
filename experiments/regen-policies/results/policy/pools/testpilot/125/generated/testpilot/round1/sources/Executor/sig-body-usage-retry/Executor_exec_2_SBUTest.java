package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBUTest {

    @Test
    public void testExecNullArray() {
        Executor exec = new Executor();

        // The current implementation throws a NullPointerException when the command
        // array is null. Verify that this exception is indeed thrown.
        assertThrows("Executor.exec should throw NullPointerException for a null command array",
                NullPointerException.class,
                () -> exec.exec((String[]) null));
    }

    @Test
    public void testExecEmptyArray() {
        Executor exec = new Executor();

        // The current implementation throws an IllegalArgumentException when the
        // command array is empty. Verify that this exception is indeed thrown.
        assertThrows("Executor.exec should throw IllegalArgumentException for an empty command array",
                IllegalArgumentException.class,
                () -> exec.exec(new String[0]));
    }
}
