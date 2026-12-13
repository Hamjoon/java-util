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
public class IOUtilities_close_11_SBUTest {

    @Test
    public void testClose() {
        // 1. Null argument – should be a no‑op and not throw.
        IOUtilities.close((Closeable) null);

        // 2. Normal Closeable – close() should be invoked exactly once.
        Closeable good = Mockito.mock(Closeable.class);
        IOUtilities.close(good);
        Mockito.verify(good, Mockito.times(1)).close();

        // 3. Closeable that throws IOException – the exception must be swallowed.
        Closeable bad = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(bad).close();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here; this catch is defensive.
        }
        // The call must not propagate the IOException.
        IOUtilities.close(bad);
        // Verify that close() was still attempted.
        Mockito.verify(bad, Mockito.times(1)).close();
    }
}
