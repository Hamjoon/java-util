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
public class IOUtilities_flush_12_SBTest {

    @Test
    public void testFlush() throws Exception {
        // 1. Verify that a non‑null Flushable has its flush() method invoked.
        Flushable normalFlushable = Mockito.mock(Flushable.class);
        IOUtilities.flush(normalFlushable);
        Mockito.verify(normalFlushable).flush();

        // 2. Verify that passing null does not throw any exception.
        // Cast null to Flushable to disambiguate the overloaded flush methods.
        IOUtilities.flush((Flushable) null); // should be a no‑op

        // 3. Verify that an IOException thrown by flush() is silently ignored.
        Flushable throwingFlushable = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("simulated")).when(throwingFlushable).flush();
        // The call must not propagate the exception.
        IOUtilities.flush(throwingFlushable);
        // Still, flush() should have been attempted.
        Mockito.verify(throwingFlushable).flush();
    }
}
