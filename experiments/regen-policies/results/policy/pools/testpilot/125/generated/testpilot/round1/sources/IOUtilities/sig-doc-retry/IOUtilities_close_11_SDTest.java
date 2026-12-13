package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_SDTest {

    @Test
    public void testClose() throws Exception {
        // 1. Normal close – verify that close() is invoked.
        Closeable normal = mock(Closeable.class);
        IOUtilities.close(normal);
        verify(normal, times(1)).close();

        // 2. Close that throws an IOException – the exception must be suppressed.
        Closeable throwing = mock(Closeable.class);
        doThrow(new IOException("simulated failure")).when(throwing).close();
        try {
            IOUtilities.close(throwing);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress exceptions thrown by Closeable.close()");
        }
        verify(throwing, times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        IOUtilities.close((Closeable) null);
    }
}
