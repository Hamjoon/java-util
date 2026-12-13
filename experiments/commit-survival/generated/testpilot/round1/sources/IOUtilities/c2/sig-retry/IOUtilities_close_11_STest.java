package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: a mock Closeable that throws IOException when close() is invoked
        Closeable mockCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(mockCloseable).close();

        // Act & Assert: calling IOUtilities.close should NOT propagate the IOException
        // (i.e., the method should swallow the exception)
        try {
            IOUtilities.close(mockCloseable);
        } catch (Exception e) {
            fail("IOUtilities.close should swallow IOException, but it threw: " + e);
        }

        // Verify that close() was indeed called exactly once on the mock
        Mockito.verify(mockCloseable, Mockito.times(1)).close();

        // Act & Assert: calling close with a null reference should be a no‑op and not throw
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but it threw: " + e);
        }
    }
}
