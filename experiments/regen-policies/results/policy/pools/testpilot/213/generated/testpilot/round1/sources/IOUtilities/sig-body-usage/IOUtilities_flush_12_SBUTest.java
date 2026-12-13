package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Flushable;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class IOUtilities_flush_12_SBUTest {

    @Test
    public void testFlush() {
        // 1. Normal flush – verify that flush() is invoked exactly once
        Flushable normal = mock(Flushable.class);
        IOUtilities.flush(normal);
        verify(normal, times(1)).flush();

        // 2. Flushable that throws IOException – the exception must be silently ignored
        Flushable throwing = mock(Flushable.class);
        try {
            doThrow(new IOException("simulated")).when(throwing).flush();
        } catch (IOException ignored) {
            // This block will never be executed; doThrow configures the mock
        }
        // No exception should propagate out of the call
        IOUtilities.flush(throwing);
        verify(throwing, times(1)).flush();

        // 3. Null argument – should be a no‑op and not throw any exception
        IOUtilities.flush((Flushable) null);
        // If we reach this point without an exception, the test passes for the null case
    }
}
