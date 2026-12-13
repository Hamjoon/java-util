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
 * Tests for {@link IOUtilities#flush(Flushable)}.
 */
public class IOUtilities_flush_12_SBDTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Flush a normal Flushable – should invoke flush() exactly once.
        Flushable normal = Mockito.mock(Flushable.class);
        IOUtilities.flush(normal);
        Mockito.verify(normal, Mockito.times(1)).flush();

        // 2. Flush a Flushable that throws IOException – the exception must be suppressed.
        Flushable throwing = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated")).when(throwing).flush();
        // No exception should propagate out of the method.
        IOUtilities.flush(throwing);
        Mockito.verify(throwing, Mockito.times(1)).flush();

        // 3. Flush a null reference – should be a no‑op and not throw.
        // Cast null to Flushable to disambiguate the overloaded method.
        IOUtilities.flush((Flushable) null);
        // If we reach here, no exception was thrown.
    }
}
