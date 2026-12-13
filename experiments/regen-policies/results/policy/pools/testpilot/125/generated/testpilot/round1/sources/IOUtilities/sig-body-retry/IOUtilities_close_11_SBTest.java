package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#close(Closeable)}.
 */
public class IOUtilities_close_11_SBTest {

    @Test
    public void testClose() {
        // 1. Normal close – verify that close() is invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Close that throws IOException – the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated")).when(throwing).close();
        } catch (IOException e) {
            // This block will never be executed; the exception is only configured for the mock.
        }
        // The method under test should not propagate the exception.
        IOUtilities.close(throwing);
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw any exception.
        try {
            // Cast null to Closeable to disambiguate the overloaded close methods.
            IOUtilities.close((Closeable) null);
        } catch (Exception e) {
            fail("IOUtilities.close(null) should not throw any exception, but threw: " + e);
        }
    }
}
