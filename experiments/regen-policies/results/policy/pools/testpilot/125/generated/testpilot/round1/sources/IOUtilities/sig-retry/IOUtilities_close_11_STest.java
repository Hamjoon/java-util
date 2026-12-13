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
public class IOUtilities_close_11_STest {

    @Test
    public void testClose() throws Exception {
        // 1. Normal Closeable – verify that close() is invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        IOUtilities.close(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Closeable that throws IOException – the utility must swallow the exception.
        Closeable throwing = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(throwing).close();
        // No exception should escape from IOUtilities.close(...)
        IOUtilities.close(throwing);
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        // Cast null to Closeable to disambiguate the overloaded close methods.
        IOUtilities.close((Closeable) null);
    }
}
