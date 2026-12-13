package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Flushable;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#flush(java.io.Flushable)}.
 */
public class IOUtilities_flush_12_SBTest {

    @Test
    public void testFlush() {
        // 1. Normal flush – the method should invoke flush() exactly once.
        Flushable normal = Mockito.mock(Flushable.class);
        IOUtilities.flush(normal);
        Mockito.verify(normal, Mockito.times(1)).flush();

        // 2. Flush that throws IOException – the exception must be swallowed.
        Flushable throwing = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated")).when(throwing).flush();
        // No exception should propagate out of the call.
        IOUtilities.flush(throwing);
        Mockito.verify(throwing, Mockito.times(1)).flush();

        // 3. Null argument – should be a no‑op and not throw.
        IOUtilities.flush((Flushable) null);
    }
}
