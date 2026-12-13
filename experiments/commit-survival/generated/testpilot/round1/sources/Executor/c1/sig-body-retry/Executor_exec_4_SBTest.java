package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1️⃣  Pass a clearly invalid command to force Runtime.exec to throw an exception.
        //    The Executor.exec method catches the exception and should return -1.
        String[] invalidCmd = new String[] { "this_command_does_not_exist_12345" };
        int resultInvalid = executor.exec(invalidCmd, null);
        assertEquals("Executor should return -1 when the command cannot be executed", -1, resultInvalid);

        // 2️⃣  Pass a null command array – this also triggers an exception inside Runtime.exec,
        //    and the method should again return -1.
        int resultNull = executor.exec((String[]) null, null);
        assertEquals("Executor should return -1 when the command array is null", -1, resultNull);
    }
}
