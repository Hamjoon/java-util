package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_close_11_SUTest {

    @Test
    public void testClose() throws Exception {
        // Scenario 1: close a normal Closeable – should invoke close() exactly once.
        Closeable normal = mock(Closeable.class);
        IOUtilities.close(normal);
        verify(normal, times(1)).close();

        // Scenario 2: close a Closeable that throws IOException – the exception must be swallowed.
        Closeable throwing = mock(Closeable.class);
        doThrow(new IOException("simulated")).when(throwing).close();
        // No exception should escape this call.
        IOUtilities.close(throwing);
        verify(throwing, times(1)).close();

        // Scenario 3: close a null reference – should be a no‑op and not throw.
        IOUtilities.close((Closeable) null);
        // If we reach this point without an exception, the test passes.
    }
}
