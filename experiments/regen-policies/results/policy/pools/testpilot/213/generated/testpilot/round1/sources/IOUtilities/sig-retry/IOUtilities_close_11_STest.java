package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.Closeable;
import java.io.IOException;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_STest {

    @Test
    public void testClose() {
        // 1. Normal close – verify that close() is invoked.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal).close();

        // 2. Close that throws IOException – the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("boom")).when(throwing).close();
        } catch (IOException ignored) {
            // Mockito.doThrow never actually throws here; this block is just for completeness.
        }
        try {
            IOUtilities.close(throwing);
            // No exception should propagate; if we reach here the behavior is correct.
        } catch (Exception e) {
            fail("IOUtilities.close should swallow IOException, but it propagated: " + e);
        }

        // 3. Null argument – should be a no‑op and not throw.
        IOUtilities.close((Closeable) null);
    }
}
