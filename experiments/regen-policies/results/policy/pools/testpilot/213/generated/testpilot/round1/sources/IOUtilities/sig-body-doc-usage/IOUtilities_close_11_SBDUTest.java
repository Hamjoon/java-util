package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class IOUtilities_close_11_SBDUTest {

    @Test
    public void testClose() {
        // 1. Normal Closeable – should be closed exactly once
        Closeable normal = mock(Closeable.class);
        IOUtilities.close(normal);
        verify(normal, times(1)).close();

        // 2. Closeable that throws IOException – exception must be suppressed
        Closeable throwing = mock(Closeable.class);
        try {
            doThrow(new IOException("simulated")).when(throwing).close();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here
        }
        // No exception should propagate from IOUtilities.close
        IOUtilities.close(throwing);
        verify(throwing, times(1)).close();

        // 3. Null argument – should be a no‑op and not throw
        IOUtilities.close((Closeable) null);
    }
}
