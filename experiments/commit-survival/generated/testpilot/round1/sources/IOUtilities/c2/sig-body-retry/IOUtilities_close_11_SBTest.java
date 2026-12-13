package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class IOUtilities_close_11_SBTest {

    @Test
    public void testClose() {
        // 1. Null argument – should be a no‑op and not throw.
        // Cast null to Closeable to disambiguate the overloaded close methods.
        IOUtilities.close((Closeable) null);

        // 2. Normal close – the close() method should be invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 3. Close that throws IOException – the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException()).when(throwing).close();
        } catch (Exception ignored) {
            // Mockito setup can throw checked exceptions; ignore for test clarity.
        }
        // No exception should propagate from IOUtilities.close(...)
        IOUtilities.close(throwing);
        // Verify that close() was still called despite the exception.
        Mockito.verify(throwing, Mockito.times(1)).close();
    }
}
