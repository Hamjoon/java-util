package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_SBUTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Normal flush – verify that flush() is invoked exactly once.
        Flushable normal = mock(Flushable.class);
        IOUtilities.flush(normal);
        verify(normal, times(1)).flush();

        // 2. Flushable that throws IOException – the method should swallow the exception.
        Flushable throwing = mock(Flushable.class);
        doThrow(new IOException("simulated")).when(throwing).flush();
        // No exception should propagate to the caller.
        IOUtilities.flush(throwing);
        verify(throwing, times(1)).flush();

        // 3. Null argument – should be a no‑op and not throw.
        IOUtilities.flush((Flushable) null);
        // Nothing to verify for null; test passes if no exception is thrown.
    }
}
