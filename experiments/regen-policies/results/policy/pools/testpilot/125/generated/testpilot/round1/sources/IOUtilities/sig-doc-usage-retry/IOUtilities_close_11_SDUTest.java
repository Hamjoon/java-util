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
public class IOUtilities_close_11_SDUTest {

    @Test
    public void testClose() {
        // 1. Normal close – verify that close() is invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Close that throws an IOException – the method must suppress the exception.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(throwing).close();
        } catch (IOException e) {
            // This block will never be executed; it's only to satisfy the compiler.
        }

        // The call must not propagate the IOException.
        try {
            IOUtilities.close(throwing);
        } catch (Exception e) {
            fail("IOUtilities.close should suppress exceptions, but threw: " + e);
        }
        // Verify that close() was still attempted.
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close should handle null without throwing, but threw: " + e);
        }
    }
}
