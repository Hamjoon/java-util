package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_STest {

    @Test
    public void testClose() {
        // 1. Normal Closeable – verify close() is invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Closeable that throws IOException – the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(throwing).close();
        try {
            IOUtilities.close(throwing);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow IOException, but it propagated: " + e);
        }
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it propagated: " + e);
        }
    }
}
